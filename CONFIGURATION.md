# Local configuration

No credentials belong in source control. Existing phone Settings always override
build-time connection defaults. Local configuration is deliberately ignored.

1. Copy `deployment.example.properties` to `deployment.local.properties`.
   Set the default ComfyUI, Tailscale and controller addresses. Optional
   `debug.keystore` preserves your signing identity; never share that key.
   `apk.directory` selects the ARM64 APK export directory.
2. Copy `runtime.example.json` to `runtime.local.json`. Relative paths resolve
   from the repository root. The example intentionally has no machine-specific
   Java or SDK location. Set `JAVA_HOME` and `ANDROID_HOME` in your shell for
   Linux builds. The Android SDK must have
   platform 35 and Build Tools 34.0.0 installed.
3. Link your existing ComfyUI installation. On Windows, run
   `scripts/link_comfyui.bat`; on Linux, run `bash scripts/link_comfyui.sh`.
   Select the existing ComfyUI source folder containing `main.py`; the helper
   records its Python interpreter in the ignored config. Then run
   `scripts/start_comfyui_control.vbs` on Windows or
   `bash scripts/start_comfyui_control.sh` on Linux to expose the authenticated
   laptop controller over Tailscale. On a new ComfyUI installation, launch it
   once using its own documented launcher to initialize its user database
   before using the controller. The generated `comfyapp-controller-url.txt`
   is the address to enter in app Settings; the token remains in
   `comfyui-control-token.txt`.
4. Build with `powershell -File .\build-local.ps1 :app:testDebugUnitTest
   :app:assembleDebug` on Windows or `bash ./build-local.sh
   :app:testDebugUnitTest :app:assembleDebug` on Linux. The wrapper uses
   repository-local Gradle cache and temporary directories. Bootstrap verifies
   the pinned Gradle wrapper JAR, and Gradle verifies its pinned distribution.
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
runtime configuration exists. Android SDK 35 and JDK 17 are required. On Linux,
install Android command-line tools and accept the Android SDK licenses with
`sdkmanager` before building. Install `platforms;android-35` and
`build-tools;34.0.0`; see Android's official SDK Manager instructions.
The bootstrap downloads only the Gradle wrapper, not ComfyUI, its dependencies,
custom nodes, or models. The secure node requires `cryptography`, `aiohttp`,
Pillow, NumPy, and PyTorch in ComfyUI's Python environment. Install missing
dependencies through that environment's own package manager and restart ComfyUI.
Never overwrite an existing custom-node directory without first comparing it.
The secure-node installer refuses to overwrite a different existing copy.

## External assets

`setup/assets-manifest.json` records the model filenames and node classes used
by included workflows. Models and third-party node packs are intentionally not
downloaded by setup: their exact source revisions, licensing, and compatibility
depend on your ComfyUI installation. Keep them in ComfyUI's normal model folders
and custom_nodes directory, not in this repository. `ComfyAppSecure` imports
PyTorch and the image/video stack supplied by the ComfyUI runtime; do not create
a second environment or upgrade that runtime wholesale just to install it.
