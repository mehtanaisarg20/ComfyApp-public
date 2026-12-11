"""ComfyUI nodes that keep ComfyApp source and result images off disk in plaintext."""

from __future__ import annotations

import io

import av
import numpy as np
import torch
from PIL import Image, ImageOps, ImageSequence

from .secure_store import SecureRequestStore, SecureStoreError, validate_request_id, validate_slot


MAX_IMAGE_PIXELS = 64_000_000
MAX_VIDEO_FRAMES = 96
MAX_VIDEO_DIMENSION = 1280
_STORE: SecureRequestStore | None = None


def configure_store(store: SecureRequestStore) -> None:
    global _STORE
    _STORE = store


def _store() -> SecureRequestStore:
    if _STORE is None:
        raise RuntimeError("ComfyAppSecure store has not been initialized.")
    return _STORE


def decode_image_bytes(payload: bytes) -> tuple[torch.Tensor, torch.Tensor]:
    """Decode an image entirely in memory using the same IMAGE/MASK contract as LoadImage."""
    source = io.BytesIO(payload)
    image_file = Image.open(source)
    output_images = []
    output_masks = []
    width = height = None
    try:
        for frame in ImageSequence.Iterator(image_file):
            frame = ImageOps.exif_transpose(frame)
            if frame.width * frame.height > MAX_IMAGE_PIXELS:
                raise SecureStoreError("Image exceeds the 64 megapixel safety limit.")
            original_mode = frame.mode
            if original_mode == "I":
                frame = frame.point(lambda value: value * (1 / 255))
            rgb = frame.convert("RGB")
            if width is None:
                width, height = rgb.size
            if rgb.size != (width, height):
                continue
            output_images.append(torch.from_numpy(np.array(rgb).astype(np.float32) / 255.0)[None,])
            if "A" in frame.getbands():
                alpha = np.array(frame.getchannel("A")).astype(np.float32) / 255.0
                output_masks.append((1.0 - torch.from_numpy(alpha)).unsqueeze(0))
            elif original_mode == "P" and "transparency" in frame.info:
                alpha = np.array(frame.convert("RGBA").getchannel("A")).astype(np.float32) / 255.0
                output_masks.append((1.0 - torch.from_numpy(alpha)).unsqueeze(0))
            else:
                output_masks.append(torch.zeros((1, 64, 64), dtype=torch.float32, device="cpu"))
            if image_file.format == "MPO":
                break
    except Exception as error:
        if isinstance(error, SecureStoreError):
            raise
        raise SecureStoreError("Encrypted source does not contain a supported image.") from error
    finally:
        image_file.close()
        source.close()

    if not output_images:
        raise SecureStoreError("Encrypted source does not contain a usable image frame.")
    return torch.cat(output_images, dim=0), torch.cat(output_masks, dim=0)


def decode_video_bytes(
    payload: bytes, start_seconds: float, fps: float, frame_count: int
) -> tuple[torch.Tensor, float]:
    """Select evenly timed RGB frames from an encrypted MP4 without creating a file."""
    if not 1 <= frame_count <= MAX_VIDEO_FRAMES:
        raise SecureStoreError(f"Frame count must be between 1 and {MAX_VIDEO_FRAMES}.")
    if not 1.0 <= fps <= 60.0:
        raise SecureStoreError("Frame rate must be between 1 and 60 FPS.")
    if start_seconds < 0:
        raise SecureStoreError("Video trim start cannot be negative.")

    source = io.BytesIO(payload)
    container = None
    frames: list[torch.Tensor] = []
    next_index = 0
    try:
        container = av.open(source, mode="r")
        stream = next((item for item in container.streams if item.type == "video"), None)
        if stream is None:
            raise SecureStoreError("Encrypted source does not contain a video stream.")
        requested = [start_seconds + index / fps for index in range(frame_count)]
        for decoded in container.decode(stream):
            if decoded.time is None:
                continue
            timestamp = float(decoded.time)
            while next_index < len(requested) and timestamp >= requested[next_index]:
                rgb = decoded.to_ndarray(format="rgb24")
                if rgb.shape[0] > MAX_VIDEO_DIMENSION or rgb.shape[1] > MAX_VIDEO_DIMENSION:
                    raise SecureStoreError("Video dimensions exceed the encrypted video limit.")
                frames.append(torch.from_numpy(rgb.astype(np.float32) / 255.0)[None,])
                next_index += 1
            if next_index == len(requested):
                break
        if not frames:
            raise SecureStoreError("No video frames were available at the selected trim point.")
        # Repeat the final decoded frame if the trimmed segment ends slightly early.
        while len(frames) < frame_count:
            frames.append(frames[-1].clone())
        return torch.cat(frames, dim=0), fps
    except SecureStoreError:
        raise
    except Exception as error:
        raise SecureStoreError("Encrypted source does not contain a supported video.") from error
    finally:
        if container is not None:
            container.close()
        source.close()


class ComfyAppSecureLoadImage:
    @classmethod
    def INPUT_TYPES(cls):
        return {
            "required": {
                "request_id": ("STRING", {"default": "", "multiline": False}),
                "slot": ("STRING", {"default": "input", "multiline": False}),
            }
        }

    RETURN_TYPES = ("IMAGE", "MASK")
    FUNCTION = "load_image"
    CATEGORY = "ComfyApp Secure"

    def load_image(self, request_id: str, slot: str):
        store = _store()
        payload = bytearray(store.consume_source(request_id, slot))
        try:
            image, mask = decode_image_bytes(bytes(payload))
        except Exception:
            # Preserve the ciphertext on a decode failure so the user can retry or cancel it.
            raise
        finally:
            for index in range(len(payload)):
                payload[index] = 0
        # The node decoded successfully, so no plaintext source ever reaches ComfyUI's input folder.
        store.delete_consumed_source(request_id, slot)
        return image, mask

    @classmethod
    def IS_CHANGED(cls, request_id: str, slot: str):
        return float("nan")

    @classmethod
    def VALIDATE_INPUTS(cls, request_id: str, slot: str):
        try:
            validate_request_id(request_id)
            validate_slot(slot)
        except SecureStoreError as error:
            return str(error)
        return True


class ComfyAppSecurePreviewImage:
    @classmethod
    def INPUT_TYPES(cls):
        return {
            "required": {
                "images": ("IMAGE",),
                "request_id": ("STRING", {"default": "", "multiline": False}),
            }
        }

    RETURN_TYPES = ()
    FUNCTION = "save_images"
    OUTPUT_NODE = True
    CATEGORY = "ComfyApp Secure"

    def save_images(self, images, request_id: str):
        validate_request_id(request_id)
        results = []
        for image in images:
            buffer = io.BytesIO()
            pil_image = None
            try:
                pixels = (255.0 * image.detach().cpu().numpy()).clip(0, 255).astype(np.uint8)
                pil_image = Image.fromarray(pixels)
                pil_image.save(buffer, format="PNG", compress_level=1)
                token = _store().put_output(request_id, buffer.getvalue())
                results.append(
                    {
                        "filename": token,
                        "token": token,
                        "request_id": request_id,
                        "subfolder": "",
                        "type": "comfyapp_secure",
                    }
                )
            finally:
                if pil_image is not None:
                    pil_image.close()
                buffer.close()
        return {"ui": {"images": results}}


class ComfyAppSecureLoadVideo:
    @classmethod
    def INPUT_TYPES(cls):
        return {
            "required": {
                "request_id": ("STRING", {"default": "", "multiline": False}),
                "slot": ("STRING", {"default": "video", "multiline": False}),
                "start_seconds": ("FLOAT", {"default": 0.0, "min": 0.0, "max": 3600.0, "step": 0.05}),
                "fps": ("FLOAT", {"default": 12.0, "min": 1.0, "max": 60.0, "step": 1.0}),
                "frame_count": ("INT", {"default": 33, "min": 1, "max": MAX_VIDEO_FRAMES}),
            }
        }

    RETURN_TYPES = ("IMAGE", "FLOAT")
    RETURN_NAMES = ("frames", "fps")
    FUNCTION = "load_video"
    CATEGORY = "ComfyApp Secure"

    def load_video(self, request_id: str, slot: str, start_seconds: float, fps: float, frame_count: int):
        store = _store()
        payload = bytearray(store.consume_source(request_id, slot))
        try:
            frames, selected_fps = decode_video_bytes(bytes(payload), start_seconds, fps, frame_count)
        finally:
            for index in range(len(payload)):
                payload[index] = 0
        store.delete_consumed_source(request_id, slot)
        return frames, selected_fps

    @classmethod
    def IS_CHANGED(cls, **_kwargs):
        return float("nan")

    @classmethod
    def VALIDATE_INPUTS(cls, request_id: str, slot: str, **_kwargs):
        try:
            validate_request_id(request_id)
            validate_slot(slot)
        except SecureStoreError as error:
            return str(error)
        return True


class ComfyAppSecurePreviewVideo:
    @classmethod
    def INPUT_TYPES(cls):
        return {
            "required": {
                "images": ("IMAGE",),
                "request_id": ("STRING", {"default": "", "multiline": False}),
                "fps": ("FLOAT", {"default": 12.0, "min": 1.0, "max": 60.0, "step": 1.0}),
            }
        }

    RETURN_TYPES = ()
    FUNCTION = "save_video"
    OUTPUT_NODE = True
    CATEGORY = "ComfyApp Secure"

    def save_video(self, images, request_id: str, fps: float):
        validate_request_id(request_id)
        buffer = io.BytesIO()
        container = None
        try:
            height = int(images.shape[1])
            width = int(images.shape[2])
            container = av.open(buffer, mode="w", format="mp4")
            stream = container.add_stream("libx264", rate=max(1, round(fps)))
            stream.width = width - (width % 2)
            stream.height = height - (height % 2)
            stream.pix_fmt = "yuv420p"
            for image in images:
                pixels = (255.0 * image.detach().cpu().numpy()).clip(0, 255).astype(np.uint8)
                frame = av.VideoFrame.from_ndarray(pixels[:stream.height, :stream.width], format="rgb24")
                for packet in stream.encode(frame):
                    container.mux(packet)
            for packet in stream.encode():
                container.mux(packet)
            token = _store().put_output(request_id, buffer.getvalue())
            return {
                "ui": {
                    "videos": [
                        {
                            "filename": token,
                            "token": token,
                            "request_id": request_id,
                            "subfolder": "",
                            "type": "comfyapp_secure",
                            "media_type": "video/mp4",
                        }
                    ]
                }
            }
        finally:
            if container is not None:
                container.close()
            buffer.close()
