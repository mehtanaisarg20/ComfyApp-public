#!/usr/bin/env bash
set -euo pipefail
repo="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
python="$(python3 -c 'import json,pathlib,sys; p=pathlib.Path(sys.argv[1]); print((json.loads(p.read_text()).get("launcher_python") or "python3") if p.is_file() else "python3")' "$repo/runtime.local.json")"
if ! command -v "$python" >/dev/null 2>&1 && [[ ! -x "$python" ]]; then echo "Launcher Python not found: $python" >&2; exit 1; fi
cd "$repo"
exec "$python" scripts/comfyui_control_server.py
