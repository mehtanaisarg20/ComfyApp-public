from __future__ import annotations

import hashlib
import logging
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlsplit


from local_config import configured_path

APK = configured_path("apk", "build/apks/ComfyApp-debug.apk")
HOST = "127.0.0.1"
PORT = 8767
CHUNK_SIZE = 1024 * 1024


class ApkHandler(BaseHTTPRequestHandler):
    server_version = "ComfyAppApk/1.0"

    def do_HEAD(self) -> None:
        self._serve(head_only=True)

    def do_GET(self) -> None:
        self._serve(head_only=False)

    def _serve(self, *, head_only: bool) -> None:
        if urlsplit(self.path).path != "/ComfyApp-debug.apk":
            self.send_error(404)
            return
        headers_sent = False
        try:
            size = APK.stat().st_size
            digest = hashlib.sha256()
            with APK.open("rb") as source:
                while chunk := source.read(CHUNK_SIZE):
                    digest.update(chunk)
            sha256 = digest.hexdigest()
            self.send_response(200)
            self.send_header("Content-Type", "application/vnd.android.package-archive")
            self.send_header("Content-Length", str(size))
            self.send_header("Content-Disposition", 'attachment; filename="ComfyApp-debug.apk"')
            self.send_header("Cache-Control", "private, no-store")
            self.send_header("X-Artifact-SHA256", sha256)
            self.end_headers()
            headers_sent = True
            if not head_only:
                with APK.open("rb") as source:
                    while chunk := source.read(CHUNK_SIZE):
                        self.wfile.write(chunk)
        except (OSError, ConnectionError) as exc:
            logging.exception("APK request failed: %s", exc)
            if not headers_sent and not self.wfile.closed:
                try:
                    self.send_error(503, "APK is temporarily unavailable")
                except OSError:
                    pass

    def log_message(self, format: str, *args: object) -> None:
        logging.info("%s - %s", self.address_string(), format % args)


if __name__ == "__main__":
    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(message)s")
    if not APK.is_file():
        raise SystemExit(f"APK not found: {APK}")
    logging.info("Serving only %s at http://%s:%s/ComfyApp-debug.apk", APK, HOST, PORT)
    ThreadingHTTPServer((HOST, PORT), ApkHandler).serve_forever()
