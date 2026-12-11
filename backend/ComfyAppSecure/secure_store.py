"""In-memory key registry and ciphertext-only storage for ComfyAppSecure."""

from __future__ import annotations

import base64
import binascii
import hashlib
import hmac
import os
import re
import secrets
import shutil
import tempfile
import threading
import time
from dataclasses import dataclass, field
from pathlib import Path
from typing import Dict, Tuple

from cryptography.exceptions import InvalidTag
from cryptography.hazmat.primitives.ciphers.aead import AESGCM


MAX_TRANSFER_BYTES = 64 * 1024 * 1024
# Sources are deleted immediately after their load node consumes them. This window only
# keeps the in-memory request key and any ciphertext-only result available while a phone
# reconnects after a long low-VRAM generation or Android process recreation.
REQUEST_TTL_SECONDS = 6 * 60 * 60
CLEANUP_INTERVAL_SECONDS = 60
NONCE_BYTES = 12
TAG_BYTES = 16

_IDENTIFIER = re.compile(r"[A-Za-z0-9][A-Za-z0-9._-]{0,95}\Z")
_TOKEN = re.compile(r"[A-Za-z0-9_-]{32,96}\Z")


class SecureStoreError(ValueError):
    """A request error safe to return to the client."""


def _validate_identifier(value: str, label: str) -> str:
    if not isinstance(value, str) or not _IDENTIFIER.fullmatch(value):
        raise SecureStoreError(f"Invalid {label}.")
    return value


def validate_request_id(value: str) -> str:
    return _validate_identifier(value, "request id")


def validate_slot(value: str) -> str:
    return _validate_identifier(value, "slot")


def validate_token(value: str) -> str:
    if not isinstance(value, str) or not _TOKEN.fullmatch(value):
        raise SecureStoreError("Invalid result token.")
    return value


def decode_aes_key(value: str) -> bytes:
    try:
        key = base64.b64decode(value, validate=True)
    except (ValueError, binascii.Error) as error:
        raise SecureStoreError("X-ComfyApp-Key must be base64-encoded AES-256 key material.") from error
    if len(key) != 32:
        raise SecureStoreError("X-ComfyApp-Key must contain exactly 32 bytes.")
    return key


def encrypt_payload(key: bytes, plaintext: bytes) -> bytes:
    """Return protocol bytes: 12-byte nonce followed by ciphertext and GCM tag."""
    nonce = os.urandom(NONCE_BYTES)
    return nonce + AESGCM(key).encrypt(nonce, plaintext, None)


def decrypt_payload(key: bytes, payload: bytes) -> bytes:
    if len(payload) < NONCE_BYTES + TAG_BYTES:
        raise SecureStoreError("Encrypted payload is too short.")
    try:
        return AESGCM(key).decrypt(payload[:NONCE_BYTES], payload[NONCE_BYTES:], None)
    except InvalidTag as error:
        raise SecureStoreError("Encrypted payload authentication failed.") from error


@dataclass
class _RequestRecord:
    key: bytearray
    key_fingerprint: bytes
    sources: Dict[str, Path] = field(default_factory=dict)
    outputs: Dict[str, Path] = field(default_factory=dict)
    touched_at: float = field(default_factory=time.monotonic)


class SecureRequestStore:
    """Stores only AES-GCM ciphertext below ``root``; all keys stay in RAM."""

    def __init__(self, root: Path, start_cleaner: bool = True) -> None:
        self._root = root.resolve()
        self._purge_orphaned_ciphertext()
        self._records: Dict[str, _RequestRecord] = {}
        self._lock = threading.RLock()
        self._shutdown = threading.Event()
        self._cleaner: threading.Thread | None = None
        if start_cleaner:
            self._cleaner = threading.Thread(
                target=self._cleanup_loop,
                name="ComfyAppSecureCleanup",
                daemon=True,
            )
            self._cleaner.start()

    def _purge_orphaned_ciphertext(self) -> None:
        """A restarted process has no keys, so old ciphertext is unrecoverable."""
        self._root.mkdir(parents=True, exist_ok=True)
        for child in self._root.iterdir():
            if child.is_dir():
                shutil.rmtree(child, ignore_errors=True)
            else:
                try:
                    child.unlink()
                except FileNotFoundError:
                    pass

    def _cleanup_loop(self) -> None:
        while not self._shutdown.wait(CLEANUP_INTERVAL_SECONDS):
            self.cleanup_expired()

    def close(self) -> None:
        self._shutdown.set()
        with self._lock:
            for request_id in list(self._records):
                self._clear_request_locked(request_id)

    def _request_dir(self, request_id: str) -> Path:
        request_dir = (self._root / request_id).resolve()
        if request_dir.parent != self._root:
            raise SecureStoreError("Invalid request id.")
        return request_dir

    @staticmethod
    def _fingerprint(key: bytes) -> bytes:
        return hashlib.sha256(key).digest()

    def _assert_ownership_locked(self, record: _RequestRecord, key: bytes) -> None:
        # compare_digest avoids an early-exit comparison of the key fingerprint.
        if not hmac.compare_digest(record.key_fingerprint, self._fingerprint(key)):
            raise SecureStoreError("Request ownership check failed.")

    def _get_or_create_record_locked(self, request_id: str, key: bytes) -> _RequestRecord:
        record = self._records.get(request_id)
        if record is None:
            record = _RequestRecord(bytearray(key), self._fingerprint(key))
            self._records[request_id] = record
        else:
            self._assert_ownership_locked(record, key)
        record.touched_at = time.monotonic()
        return record

    def register_request(self, request_id: str, key: bytes) -> None:
        """Create the in-memory key record before a job that has no image upload."""
        request_id = validate_request_id(request_id)
        if len(key) != 32:
            raise SecureStoreError("Request key must contain exactly 32 bytes.")
        with self._lock:
            self.cleanup_expired()
            self._get_or_create_record_locked(request_id, key)

    @staticmethod
    def _wipe_key(key: bytearray) -> None:
        for index in range(len(key)):
            key[index] = 0

    def _atomic_write(self, destination: Path, payload: bytes) -> None:
        destination.parent.mkdir(parents=True, exist_ok=True)
        file_descriptor, temporary_name = tempfile.mkstemp(
            prefix=".writing_",
            suffix=".bin",
            dir=str(destination.parent),
        )
        try:
            with os.fdopen(file_descriptor, "wb") as temporary_file:
                temporary_file.write(payload)
                temporary_file.flush()
                os.fsync(temporary_file.fileno())
            os.replace(temporary_name, destination)
        except Exception:
            try:
                os.unlink(temporary_name)
            except FileNotFoundError:
                pass
            raise

    def _delete_path(self, path: Path) -> None:
        try:
            path.unlink()
        except FileNotFoundError:
            pass

    def _clear_request_locked(self, request_id: str) -> None:
        record = self._records.pop(request_id, None)
        if record is not None:
            self._wipe_key(record.key)
        request_dir = self._request_dir(request_id)
        if request_dir.exists():
            shutil.rmtree(request_dir, ignore_errors=True)

    def cleanup_expired(self) -> None:
        cutoff = time.monotonic() - REQUEST_TTL_SECONDS
        with self._lock:
            for request_id, record in list(self._records.items()):
                if record.touched_at < cutoff:
                    self._clear_request_locked(request_id)

    def put_source(self, request_id: str, slot: str, key: bytes, ciphertext: bytes) -> None:
        request_id = validate_request_id(request_id)
        slot = validate_slot(slot)
        if len(ciphertext) > MAX_TRANSFER_BYTES:
            raise SecureStoreError("Encrypted upload exceeds the 64 MiB limit.")
        # Authenticate before committing ciphertext to disk. The plaintext is not persisted.
        plaintext = bytearray(decrypt_payload(key, ciphertext))
        try:
            if not plaintext:
                raise SecureStoreError("Encrypted upload is empty.")
        finally:
            for index in range(len(plaintext)):
                plaintext[index] = 0

        with self._lock:
            self.cleanup_expired()
            record = self._get_or_create_record_locked(request_id, key)
            destination = self._request_dir(request_id) / f"source_{slot}.bin"
            self._atomic_write(destination, ciphertext)
            previous = record.sources.get(slot)
            record.sources[slot] = destination
            if previous is not None and previous != destination:
                self._delete_path(previous)

    def consume_source(self, request_id: str, slot: str) -> bytes:
        request_id = validate_request_id(request_id)
        slot = validate_slot(slot)
        with self._lock:
            self.cleanup_expired()
            record = self._records.get(request_id)
            if record is None:
                raise SecureStoreError("Secure request is unavailable or has expired.")
            source = record.sources.get(slot)
            if source is None or not source.is_file():
                raise SecureStoreError("Secure source image is unavailable.")
            ciphertext = source.read_bytes()
            if len(ciphertext) > MAX_TRANSFER_BYTES:
                raise SecureStoreError("Encrypted source exceeds the 64 MiB limit.")
            plaintext = decrypt_payload(bytes(record.key), ciphertext)
            record.touched_at = time.monotonic()
            return plaintext

    def delete_consumed_source(self, request_id: str, slot: str) -> None:
        request_id = validate_request_id(request_id)
        slot = validate_slot(slot)
        with self._lock:
            record = self._records.get(request_id)
            if record is None:
                return
            source = record.sources.pop(slot, None)
            if source is not None:
                self._delete_path(source)
            record.touched_at = time.monotonic()

    def put_output(self, request_id: str, plaintext: bytes) -> str:
        request_id = validate_request_id(request_id)
        if len(plaintext) > MAX_TRANSFER_BYTES:
            raise SecureStoreError("Encrypted result exceeds the 64 MiB limit.")
        with self._lock:
            self.cleanup_expired()
            record = self._records.get(request_id)
            if record is None:
                raise SecureStoreError("Secure request is unavailable or has expired.")
            ciphertext = encrypt_payload(bytes(record.key), plaintext)
            token = secrets.token_urlsafe(32)
            destination = self._request_dir(request_id) / f"output_{token}.bin"
            self._atomic_write(destination, ciphertext)
            record.outputs[token] = destination
            record.touched_at = time.monotonic()
            return token

    def take_output(self, request_id: str, token: str, key: bytes) -> bytes:
        ciphertext = self.read_output(request_id, token, key)
        self.ack_output(request_id, token, key)
        return ciphertext

    def read_output(self, request_id: str, token: str, key: bytes) -> bytes:
        request_id = validate_request_id(request_id)
        token = validate_token(token)
        with self._lock:
            self.cleanup_expired()
            record = self._records.get(request_id)
            if record is None:
                raise SecureStoreError("Secure result is unavailable or has expired.")
            self._assert_ownership_locked(record, key)
            output = record.outputs.get(token)
            if output is None or not output.is_file():
                raise SecureStoreError("Secure result is unavailable or has expired.")
            ciphertext = output.read_bytes()
            record.touched_at = time.monotonic()
            return ciphertext

    def ack_output(self, request_id: str, token: str, key: bytes) -> None:
        request_id = validate_request_id(request_id)
        token = validate_token(token)
        with self._lock:
            self.cleanup_expired()
            record = self._records.get(request_id)
            if record is None:
                return
            self._assert_ownership_locked(record, key)
            output = record.outputs.pop(token, None)
            if output is None:
                return
            self._delete_path(output)
            record.touched_at = time.monotonic()
            if not record.outputs:
                self._clear_request_locked(request_id)

    def cancel_request(self, request_id: str, key: bytes) -> None:
        request_id = validate_request_id(request_id)
        with self._lock:
            self.cleanup_expired()
            record = self._records.get(request_id)
            if record is None:
                return
            self._assert_ownership_locked(record, key)
            self._clear_request_locked(request_id)
