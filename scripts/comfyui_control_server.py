from __future__ import annotations

import argparse
import base64
import hmac
import ipaddress
import json
import logging
import os
import signal
import shutil
import secrets
import socket
import subprocess
import threading
import time
import urllib.error
import urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlsplit


from local_config import APP_ROOT, CONFIG, configured_path

COMFY_ROOT = configured_path("comfy_root", "../ComfyUI")
COMFY_PYTHON = configured_path("comfy_python", str(COMFY_ROOT / (".venv/Scripts/python.exe" if os.name == "nt" else ".venv/bin/python")))
COMFY_USER_DIR = COMFY_ROOT / "user"
COMFY_DATABASE = COMFY_USER_DIR / "comfyui.db"
COMFY_BACKUP_DIR = APP_ROOT / "backups" / "cu130-promotion-20260926"
COMFY_LOG = APP_ROOT / "comfyui-managed.log"
TOKEN_FILE = APP_ROOT / "comfyui-control-token.txt"
PHONE_LINK_FILE = APP_ROOT / "comfyapp-controller-url.txt"
LOG_FILE = APP_ROOT / "comfyui-control.log"
PORT = 8768
COMFY_PORT = 8188
MOUNT = "/comfy-control"


def ensure_token() -> tuple[str, bool]:
    APP_ROOT.mkdir(parents=True, exist_ok=True)
    if TOKEN_FILE.is_file():
        token = TOKEN_FILE.read_text(encoding="ascii").strip()
        if len(token) >= 40:
            return token, False
    token = base64.urlsafe_b64encode(secrets.token_bytes(36)).decode("ascii").rstrip("=")
    temporary = TOKEN_FILE.with_suffix(".tmp")
    temporary.write_text(token, encoding="ascii")
    os.replace(temporary, TOKEN_FILE)
    return token, True


def comfy_healthy() -> bool:
    try:
        with urllib.request.urlopen(f"http://127.0.0.1:{COMFY_PORT}/system_stats", timeout=1.5) as response:
            return response.status == 200
    except (OSError, urllib.error.URLError):
        return False


def tailscale_ipv4() -> str:
    configured = str(CONFIG.get("tailscale_exe") or "tailscale").strip()
    tailscale = Path(configured).expanduser()
    explicit_path = tailscale.is_absolute() or tailscale.parent != Path(".") or "/" in configured or "\\" in configured
    if explicit_path:
        executable = str(tailscale)
        if not tailscale.is_file():
            return "127.0.0.1"
    else:
        executable = shutil.which(configured)
        if not executable:
            return "127.0.0.1"
    try:
        result = subprocess.run([executable, "ip", "-4"], capture_output=True, text=True, timeout=5, check=False)
        candidate = result.stdout.strip().splitlines()[0]
        address = ipaddress.ip_address(candidate)
        if address.version == 4 and address in ipaddress.ip_network("100.64.0.0/10"):
            return str(address)
    except (OSError, IndexError, ValueError, subprocess.TimeoutExpired):
        pass
    return "127.0.0.1"


def write_phone_link() -> None:
    address = tailscale_ipv4()
    if address == "127.0.0.1":
        text = "Tailscale is not connected. Sign in to Tailscale, then restart the ComfyApp controller.\n"
    else:
        text = f"http://{address}:{PORT}\n"
    temporary = PHONE_LINK_FILE.with_suffix(".tmp")
    temporary.write_text(text, encoding="utf-8")
    os.replace(temporary, PHONE_LINK_FILE)


class ComfyController:
    def __init__(self) -> None:
        self._lock = threading.RLock()
        self._process: subprocess.Popen[bytes] | None = None
        self._started_at: float | None = None
        self._last_error: str | None = None

    def status(self) -> dict[str, object]:
        healthy = comfy_healthy()
        tailnet_ip = tailscale_ipv4()
        comfyui_address = f"http://{tailnet_ip}:{COMFY_PORT}" if tailnet_ip != "127.0.0.1" else None
        with self._lock:
            process = self._process
            if process is not None and process.poll() is not None:
                if not healthy:
                    self._last_error = f"ComfyUI exited with code {process.returncode}. Check {COMFY_LOG}."
                self._process = None
            starting = self._process is not None and not healthy
            managed = healthy and self._process is not None
            return {
                "controller": "online",
                "comfyui": "running" if healthy else ("starting" if starting else "stopped"),
                "managed": managed,
                "port": COMFY_PORT,
                "comfyui_address": comfyui_address,
                "message": self._last_error or ("ComfyUI is running." if healthy else "ComfyUI is stopped."),
            }

    def start(self) -> tuple[int, dict[str, object]]:
        with self._lock:
            if comfy_healthy():
                return 200, self.status()
            if self._process is not None and self._process.poll() is None:
                return 202, self.status()
            if not COMFY_PYTHON.is_file() or not (COMFY_ROOT / "main.py").is_file():
                helper = "scripts/link_comfyui.bat" if os.name == "nt" else "scripts/link_comfyui.sh"
                return 503, {"error": f"Linked ComfyUI Python or main.py was not found. Run {helper} on the ComfyUI host."}
            try:
                runtime_check = subprocess.run(
                    [str(COMFY_PYTHON), "-c", "import torch; print(torch.__version__)"],
                    capture_output=True,
                    text=True,
                    timeout=30,
                    check=False,
                )
            except (OSError, subprocess.TimeoutExpired) as exc:
                return 503, {"error": f"Could not verify the linked ComfyUI Python runtime: {exc}"}
            if runtime_check.returncode != 0:
                return 503, {
                    "error": "The linked Python cannot import PyTorch. Run the ComfyUI link helper and select its working Python interpreter.",
                }
            if not COMFY_DATABASE.is_file():
                return 503, {"error": "The existing ComfyUI database is missing; refusing to create a new database."}
            occupied = [port for port in (8188, 8189) if self._port_listening(port)]
            if occupied:
                return 409, {"error": f"ComfyUI port preflight failed; listening port(s): {', '.join(map(str, occupied))}."}
            try:
                COMFY_BACKUP_DIR.mkdir(parents=True, exist_ok=True)
                backup_db = COMFY_BACKUP_DIR / "comfyui.db.before-cu130"
                if not backup_db.exists():
                    shutil.copy2(COMFY_DATABASE, backup_db)
                    for suffix in ("-wal", "-shm"):
                        companion = Path(str(COMFY_DATABASE) + suffix)
                        if companion.is_file():
                            shutil.copy2(companion, COMFY_BACKUP_DIR / f"comfyui.db{suffix}.before-cu130")
                temp_dir = COMFY_ROOT / ".tmp"
                cache_dir = COMFY_ROOT / ".cache"
                temp_dir.mkdir(parents=True, exist_ok=True)
                cache_dir.mkdir(parents=True, exist_ok=True)
                log = COMFY_LOG.open("ab", buffering=0)
                env = os.environ.copy()
                env.update({
                    "COMFY_USER_DIR": str(COMFY_USER_DIR),
                    "COMFY_DATABASE_URL": "sqlite:///" + COMFY_DATABASE.as_posix(),
                    "TEMP": str(temp_dir),
                    "TMP": str(temp_dir),
                    "TMPDIR": str(temp_dir),
                    "PYTHONUTF8": "1",
                    "PYTHONIOENCODING": "utf-8",
                    "PIP_CACHE_DIR": str(cache_dir / "pip"),
                    "HF_HOME": str(cache_dir / "huggingface"),
                    "HUGGINGFACE_HUB_CACHE": str(cache_dir / "huggingface" / "hub"),
                    "TRANSFORMERS_CACHE": str(cache_dir / "huggingface" / "transformers"),
                    "TORCH_HOME": str(cache_dir / "torch"),
                    "XDG_CACHE_HOME": str(cache_dir),
                    "CUDA_CACHE_PATH": str(cache_dir / "nv"),
                    "COMFYUI_MANAGER_PATH": str(COMFY_ROOT / "custom_nodes" / "ComfyUI-Manager"),
                })
                launch_options = {"creationflags": subprocess.CREATE_NEW_PROCESS_GROUP | subprocess.DETACHED_PROCESS} if os.name == "nt" else {"start_new_session": True}
                self._process = subprocess.Popen(
                    [
                        str(COMFY_PYTHON), str(COMFY_ROOT / "main.py"),
                        "--listen", "0.0.0.0", "--port", str(COMFY_PORT),
                        "--disable-auto-launch", "--user-directory", str(COMFY_USER_DIR),
                        "--database-url", "sqlite:///" + COMFY_DATABASE.as_posix(),
                    ],
                    cwd=str(COMFY_ROOT),
                    env=env,
                    stdin=subprocess.DEVNULL,
                    stdout=log,
                    stderr=subprocess.STDOUT,
                    **launch_options,
                )
                log.close()
                self._started_at = time.time()
                self._last_error = None
                logging.info("Started linked ComfyUI PID %s", self._process.pid)
                return 202, self.status()
            except OSError as exc:
                self._last_error = str(exc)
                logging.exception("Could not start ComfyUI")
                return 500, {"error": self._last_error}

    @staticmethod
    def _port_listening(port: int) -> bool:
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as probe:
            probe.settimeout(0.4)
            return probe.connect_ex(("127.0.0.1", port)) == 0

    def stop(self) -> tuple[int, dict[str, object]]:
        with self._lock:
            managed = self._process
            if managed is not None and managed.poll() is None:
                pid = managed.pid
            elif not comfy_healthy():
                self._process = None
                return 200, self.status()
            else:
                pid = self._comfy_process_id()
        if pid is None:
            return 409, {"error": "Refusing to stop an unrecognized process on the ComfyUI port."}
        try:
            if os.name == "nt":
                completed = subprocess.run(
                    ["taskkill.exe", "/PID", str(pid), "/T", "/F"],
                    capture_output=True,
                    text=True,
                    timeout=10,
                    check=False,
                )
                if completed.returncode != 0:
                    return 500, {"error": completed.stderr.strip() or completed.stdout.strip() or "Could not stop ComfyUI."}
            elif managed is not None and managed.poll() is None:
                os.killpg(os.getpgid(pid), signal.SIGTERM)
                try:
                    managed.wait(timeout=10)
                except subprocess.TimeoutExpired:
                    os.killpg(os.getpgid(pid), signal.SIGKILL)
                    managed.wait(timeout=5)
            else:
                return 409, {"error": "ComfyUI is running but was not started by this controller; refusing to stop an unowned process."}
            with self._lock:
                self._process = None
                self._last_error = None
            logging.info("Stopped verified ComfyUI process tree at PID %s", pid)
            return 200, {"controller": "online", "comfyui": "stopping", "managed": True, "port": COMFY_PORT}
        except (OSError, subprocess.TimeoutExpired) as exc:
            logging.exception("Could not stop ComfyUI")
            return 500, {"error": str(exc)}

    @staticmethod
    def _comfy_process_id() -> int | None:
        if os.name != "nt":
            return None
        script = r'''
$port = __PORT__
$listen = Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $listen) { exit 3 }
$p = Get-CimInstance Win32_Process -Filter ("ProcessId = " + $listen.OwningProcess)
if (-not $p) { exit 4 }
$exe = '__EXE__'
$main = '__MAIN__'
if ($p.ExecutablePath -ine $exe -or $p.CommandLine -notlike ('*' + $main + '*')) { exit 5 }
[Console]::Write($p.ProcessId)
'''
        script = script.replace("__PORT__", str(COMFY_PORT)).replace("__EXE__", str(COMFY_PYTHON).replace("'", "''")).replace("__MAIN__", str(COMFY_ROOT / "main.py").replace("'", "''"))
        try:
            result = subprocess.run(
                ["powershell.exe", "-NoProfile", "-NonInteractive", "-Command", script],
                capture_output=True,
                text=True,
                timeout=8,
                check=False,
            )
            if result.returncode != 0:
                logging.warning("ComfyUI stop verification rejected process: %s", result.stderr.strip())
                return None
            return int(result.stdout.strip())
        except (OSError, ValueError, subprocess.TimeoutExpired):
            logging.exception("Could not verify the process bound to the ComfyUI port")
            return None


def request_path(path: str) -> str:
    path = urlsplit(path).path.rstrip("/") or "/"
    if path == MOUNT:
        return "/"
    if path.startswith(MOUNT + "/"):
        return path[len(MOUNT):]
    return path


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--ensure-token", action="store_true")
    args = parser.parse_args()
    token, created = ensure_token()
    if args.ensure_token:
        if created:
            print(f"[ComfyApp] Control token created. Paste this into Settings once:\n{token}")
        else:
            print(f"[ComfyApp] Control token is stored at {TOKEN_FILE}; it was not changed.")
        return

    write_phone_link()

    logging.basicConfig(
        filename=str(LOG_FILE),
        level=logging.INFO,
        format="%(asctime)s %(levelname)s %(message)s",
    )
    controller = ComfyController()

    class Handler(BaseHTTPRequestHandler):
        server_version = "ComfyAppControl/1.0"

        def _authorized(self) -> bool:
            try:
                peer = ipaddress.ip_address(self.client_address[0])
            except ValueError:
                peer = None
            tailnet_peer = peer is not None and (
                peer in ipaddress.ip_network("100.64.0.0/10") or
                (peer.version == 6 and peer in ipaddress.ip_network("fd7a:115c:a1e0::/48"))
            )
            if not tailnet_peer:
                self._respond(403, {"error": "Tailscale peer connections only."})
                return False
            authorization = self.headers.get("Authorization", "")
            supplied = authorization.removeprefix("Bearer ").strip()
            if not supplied or not hmac.compare_digest(supplied, token):
                self._respond(401, {"error": "A valid controller token is required."})
                return False
            return True

        def _respond(self, status: int, payload: dict[str, object]) -> None:
            body = json.dumps(payload).encode("utf-8")
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.send_header("Cache-Control", "no-store")
            self.end_headers()
            self.wfile.write(body)

        def do_GET(self) -> None:
            if not self._authorized():
                return
            if request_path(self.path) == "/status":
                self._respond(200, controller.status())
            else:
                self._respond(404, {"error": "Unknown control endpoint."})

        def do_POST(self) -> None:
            if not self._authorized():
                return
            path = request_path(self.path)
            if path == "/start":
                status, payload = controller.start()
            elif path == "/stop":
                status, payload = controller.stop()
            else:
                status, payload = 404, {"error": "Unknown control endpoint."}
            self._respond(status, payload)

        def log_message(self, fmt: str, *args: object) -> None:
            logging.info("%s %s", self.address_string(), fmt % args)

    host = tailscale_ipv4()
    server = ThreadingHTTPServer((host, PORT), Handler)
    server.daemon_threads = True
    logging.info("ComfyApp controller listening on Tailscale address %s:%s; ComfyUI port %s", host, PORT, COMFY_PORT)
    server.serve_forever()


if __name__ == "__main__":
    main()
