"""Machine configuration shared by the optional desktop helpers."""
import json
from pathlib import Path

APP_ROOT = Path(__file__).resolve().parent.parent
CONFIG_FILE = APP_ROOT / "runtime.local.json"
CONFIG = json.loads(CONFIG_FILE.read_text(encoding="utf-8")) if CONFIG_FILE.is_file() else {}

def configured_path(key, default):
    path = Path(CONFIG.get(key) or default).expanduser()
    return path if path.is_absolute() else (APP_ROOT / path).resolve()
