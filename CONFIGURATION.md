# Local configuration

No credentials belong in source control. Existing phone Settings always override
build-time connection defaults. Local configuration is deliberately ignored.

1. Copy `deployment.example.properties` to `deployment.local.properties`.
   Set the default ComfyUI, Tailscale and controller addresses. Optional
   `debug.keystore` preserves your signing identity; never share that key.
   `apk.directory` selects the ARM64 APK export directory.
2. Copy `runtime.example.json` to `runtime.local.json`. Set existing ComfyUI,
   Python, JDK 17, Android SDK and APK locations. Relative paths resolve from
   the repository root. Use forward slashes in JSON and properties paths.
3. On Windows, run `scripts/link_comfyui.bat` and choose the ComfyUI source folder
   containing `main.py`. It detects a bundled or virtual Python runtime when
   possible and updates only `runtime.local.json`. Then run
   `scripts/start_comfyui_control.vbs` to expose the authenticated laptop
   controller over Tailscale. The generated `comfyapp-controller-url.txt` is
   the address to enter in the app; the token remains in
   `comfyui-control-token.txt`.
4. Run `powershell -File .\build-local.ps1 :app:testDebugUnitTest :app:assembleDebug`.
   The wrapper uses repository-local Gradle cache and temporary directories. The
   build script obtains the pinned Gradle wrapper JAR and verifies its SHA-256.
For a generic build without local defaults, use Gradle directly with JDK 17 and
the Android SDK configured in your environment or ignored `local.properties`.
The app supports configuring server addresses in Settings. Example Tailscale
names are placeholders, not working endpoints.

Current local values and signing paths were preserved in ignored files. Existing
installed-app preferences are not erased or changed by this migration. Rebuilding
is necessary to change build-time defaults. Model installation and ComfyUI custom
nodes remain separate setup requirements; this change does not download models
or modify the active ComfyUI environment.

The source for ComfyAppSecure is in `backend/ComfyAppSecure`. Copy that folder
into your ComfyUI `custom_nodes` directory and restart ComfyUI. Install its
Python dependencies in the existing ComfyUI environment, not a second one.
Check `/comfyapp_secure/status` before connecting. Other workflow-specific nodes
and models must also be installed separately; the phone client does not contain
an inference engine or model weights.

For a clean build, the script uses `JAVA_HOME` and `ANDROID_HOME` when no local
runtime configuration exists. Android SDK 35 and JDK 17 are required. The
bootstrap downloads only the Gradle wrapper, not ComfyUI, its dependencies,
custom nodes, or models. The secure node requires `cryptography`, `aiohttp`,
Pillow, NumPy, and PyTorch in ComfyUI's Python environment. Install missing
dependencies through that environment's own package manager and restart ComfyUI.
Never overwrite an existing custom-node directory without first comparing it.
