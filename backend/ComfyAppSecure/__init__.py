"""AES-256-GCM transport endpoints and ComfyUI nodes for ComfyApp."""

from __future__ import annotations

from pathlib import Path

from aiohttp import web
from server import PromptServer

from .nodes import (
    ComfyAppSecureLoadImage,
    ComfyAppSecureLoadVideo,
    ComfyAppSecurePreviewImage,
    ComfyAppSecurePreviewVideo,
    configure_store,
)
from .secure_store import MAX_TRANSFER_BYTES, SecureRequestStore, SecureStoreError, decode_aes_key


STORE = SecureRequestStore(Path(__file__).resolve().parent / "secure_temp")
configure_store(STORE)
VERSION = "1.2.0"


def _required_header(request: web.Request, name: str) -> str:
    value = request.headers.get(name)
    if not value:
        raise SecureStoreError(f"Missing required header {name}.")
    return value


def _request_key(request: web.Request) -> bytes:
    return decode_aes_key(_required_header(request, "X-ComfyApp-Key"))


def _error_response(error: SecureStoreError, status: int = 400) -> web.Response:
    return web.json_response({"error": str(error)}, status=status)


@PromptServer.instance.routes.post("/comfyapp_secure/upload")
async def secure_upload(request: web.Request) -> web.Response:
    try:
        request_id = _required_header(request, "X-ComfyApp-Request")
        slot = _required_header(request, "X-ComfyApp-Slot")
        key = _request_key(request)
        if request.content_length is not None and request.content_length > MAX_TRANSFER_BYTES:
            raise SecureStoreError("Encrypted upload exceeds the 64 MiB limit.")
        chunks = []
        received = 0
        async for chunk in request.content.iter_chunked(64 * 1024):
            received += len(chunk)
            if received > MAX_TRANSFER_BYTES:
                raise SecureStoreError("Encrypted upload exceeds the 64 MiB limit.")
            chunks.append(chunk)
        STORE.put_source(request_id, slot, key, b"".join(chunks))
        return web.json_response({"request_id": request_id, "slot": slot}, status=201)
    except SecureStoreError as error:
        return _error_response(error)


@PromptServer.instance.routes.post("/comfyapp_secure/request")
async def secure_register_request(request: web.Request) -> web.Response:
    """Register an encrypted result channel for workflows without source uploads."""
    try:
        request_id = _required_header(request, "X-ComfyApp-Request")
        key = _request_key(request)
        STORE.register_request(request_id, key)
        return web.json_response({"request_id": request_id}, status=201)
    except SecureStoreError as error:
        return _error_response(error)


@PromptServer.instance.routes.get("/comfyapp_secure/status")
async def secure_status(_: web.Request) -> web.Response:
    # Deliberately static: no request state, keys, paths, ciphertext, or image metadata is exposed.
    return web.json_response(
        {
            "comfyapp_secure": True,
            "version": VERSION,
            "protocol": "aes-256-gcm-nonce12-ciphertext-tag16",
            "capabilities": [
                "encrypted_upload",
                "request_registration",
                "encrypted_result",
                "encrypted_video",
                "one_time_result_tokens",
                "repeatable_result_read",
                "explicit_result_ack",
                "ttl_cleanup",
            ],
        },
        headers={"Cache-Control": "no-store"},
    )


@PromptServer.instance.routes.get("/comfyapp_secure/result")
async def secure_result(request: web.Request) -> web.Response:
    try:
        request_id = request.query.get("request_id", "")
        token = request.query.get("token", "")
        key = _request_key(request)
        ciphertext = STORE.take_output(request_id, token, key)
        return web.Response(
            body=ciphertext,
            content_type="application/octet-stream",
            headers={"Cache-Control": "no-store"},
        )
    except SecureStoreError as error:
        return _error_response(error, status=404 if "unavailable" in str(error) else 400)


@PromptServer.instance.routes.get("/comfyapp_secure/result/peek")
async def secure_result_peek(request: web.Request) -> web.Response:
    try:
        ciphertext = STORE.read_output(
            request.query.get("request_id", ""), request.query.get("token", ""), _request_key(request)
        )
        return web.Response(body=ciphertext, content_type="application/octet-stream", headers={"Cache-Control": "no-store"})
    except SecureStoreError as error:
        return _error_response(error, status=404 if "unavailable" in str(error) else 400)


@PromptServer.instance.routes.post("/comfyapp_secure/result/ack")
async def secure_result_ack(request: web.Request) -> web.Response:
    try:
        STORE.ack_output(
            request.query.get("request_id", ""), request.query.get("token", ""), _request_key(request)
        )
        return web.Response(status=204, headers={"Cache-Control": "no-store"})
    except SecureStoreError as error:
        return _error_response(error)


@PromptServer.instance.routes.delete("/comfyapp_secure/request/{request_id}")
async def secure_delete(request: web.Request) -> web.Response:
    try:
        key = _request_key(request)
        STORE.cancel_request(request.match_info["request_id"], key)
        return web.Response(status=204, headers={"Cache-Control": "no-store"})
    except SecureStoreError as error:
        return _error_response(error)


NODE_CLASS_MAPPINGS = {
    "ComfyAppSecureLoadImage": ComfyAppSecureLoadImage,
    "ComfyAppSecureLoadVideo": ComfyAppSecureLoadVideo,
    "ComfyAppSecurePreviewImage": ComfyAppSecurePreviewImage,
    "ComfyAppSecurePreviewVideo": ComfyAppSecurePreviewVideo,
}

NODE_DISPLAY_NAME_MAPPINGS = {
    "ComfyAppSecureLoadImage": "ComfyApp Secure Load Image",
    "ComfyAppSecureLoadVideo": "ComfyApp Secure Load Video",
    "ComfyAppSecurePreviewImage": "ComfyApp Secure Preview Image",
    "ComfyAppSecurePreviewVideo": "ComfyApp Secure Preview Video",
}

__all__ = ["NODE_CLASS_MAPPINGS", "NODE_DISPLAY_NAME_MAPPINGS"]
