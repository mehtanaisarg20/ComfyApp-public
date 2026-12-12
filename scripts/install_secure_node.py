from __future__ import annotations

import argparse
import hashlib
import shutil
from pathlib import Path


def digest(path: Path) -> str:
    value = hashlib.sha256()
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            value.update(block)
    return value.hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser(description="Install ComfyAppSecure into an existing ComfyUI custom_nodes folder.")
    parser.add_argument("--comfy-root", required=True, type=Path, help="Existing ComfyUI folder containing main.py")
    args = parser.parse_args()
    repo = Path(__file__).resolve().parents[1]
    source = repo / "backend" / "ComfyAppSecure"
    comfy_root = args.comfy_root.expanduser().resolve()
    target = comfy_root / "custom_nodes" / "ComfyAppSecure"
    if not (comfy_root / "main.py").is_file():
        parser.error("--comfy-root must be an existing ComfyUI source folder containing main.py")
    source_files = sorted(source.glob("*.py"))
    if not source_files:
        parser.error(f"No secure-node Python source found under {source}")
    if target.exists():
        current = sorted(target.glob("*.py"))
        same = [p.name for p in current] == [p.name for p in source_files] and all(
            digest(target / p.name) == digest(p) for p in source_files
        )
        if same:
            print(f"ComfyAppSecure is already current: {target}")
            return 0
        parser.error(f"Refusing to overwrite existing custom node {target}; compare or back it up first")
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copytree(source, target, ignore=shutil.ignore_patterns("__pycache__", "secure_temp", "*.pyc"))
    print(f"Installed ComfyAppSecure source at {target}")
    print("Install only missing Python dependencies into ComfyUI's existing Python runtime, then restart ComfyUI.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
