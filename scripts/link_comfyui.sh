#!/usr/bin/env bash
set -euo pipefail
repo="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
read -r -p 'Path to the existing ComfyUI folder containing main.py: ' comfy_root
comfy_root="$(realpath "$comfy_root")"
[[ -f "$comfy_root/main.py" ]] || { echo 'Selected folder does not contain main.py.' >&2; exit 1; }
python=""
for candidate in "$comfy_root/.venv/bin/python" "$comfy_root/venv/bin/python"; do
  if [[ -x "$candidate" ]]; then python="$candidate"; break; fi
done
if [[ -z "$python" ]]; then
  read -r -p 'Python executable used by ComfyUI: ' python
  python="$(realpath "$python")"
fi
[[ -x "$python" ]] || { echo 'Selected Python is not executable.' >&2; exit 1; }
"$python" -c 'import torch; print("ComfyUI Python:", __import__("sys").executable); print("PyTorch:", torch.__version__)' || {
  echo 'Selected Python cannot import PyTorch; choose ComfyUI’s working runtime.' >&2; exit 1;
}
export COMFYAPP_REPO="$repo" COMFYAPP_ROOT="$comfy_root" COMFYAPP_PYTHON="$python"
python3 - <<'PY'
import json, os, pathlib, tempfile
repo = pathlib.Path(os.environ["COMFYAPP_REPO"])
target = repo / "runtime.local.json"
config = json.loads(target.read_text(encoding="utf-8")) if target.exists() else {}
config["comfy_root"] = os.environ["COMFYAPP_ROOT"]
config["comfy_python"] = os.environ["COMFYAPP_PYTHON"]
fd, temp_name = tempfile.mkstemp(prefix="runtime.", suffix=".tmp", dir=repo)
try:
    with os.fdopen(fd, "w", encoding="utf-8") as stream:
        json.dump(config, stream, indent=2)
        stream.write("\n")
    os.replace(temp_name, target)
finally:
    if os.path.exists(temp_name): os.unlink(temp_name)
print(f"Linked ComfyUI from {target}")
PY
