# ComfyApp

Android controller for ComfyUI image and experimental video-edit workflows.
Source and generated media use the ComfyAppSecure encrypted transport. Pixels
necessarily exist in RAM/VRAM during inference; this is not protection against
inspection of a live process.

## Install from Git

This repository contains the Android client, optional laptop controller, and
ComfyAppSecure source. It does **not** contain ComfyUI, model weights, other
custom nodes, a signing key, or user data. See [CONFIGURATION.md](CONFIGURATION.md)
and [setup/assets-manifest.json](setup/assets-manifest.json) before setup.

Requirements for building the Android app: JDK 17, Android SDK platform 35,
Build Tools 34.0.0 (selected by the pinned Android Gradle Plugin 8.7.3), Git,
and network access to Google Maven/Maven Central. The
Gradle 8.10.2 wrapper and its bootstrap JAR are checksum-verified. The first
build downloads Gradle and Android/Gradle dependencies.

Windows PowerShell (the one-command path detects/reuses JDK 17 and Android SDK
components, creates ignored local config files only if absent, runs unit tests,
and builds the phone APK):

```powershell
git clone https://github.com/mehtanaisarg20/ComfyApp-public.git ComfyApp
cd ComfyApp
powershell -ExecutionPolicy Bypass -File .\setup-windows.ps1
```

Install the resulting `build\apks\ComfyApp-debug.apk` on an ARM64 Android
phone, or run `adb install -r build\apks\ComfyApp-debug.apk` with USB debugging
enabled. To build without running the setup checks again, use
`powershell -File .\build-local.ps1 :app:testDebugUnitTest :app:assembleDebug`.
The setup uses existing environment variables or ignored local configuration;
it does not download models, ComfyUI, Python, Java, or Android SDK components.

Linux (Android SDK/JDK must be installed and configured):

```bash
git clone https://github.com/mehtanaisarg20/ComfyApp-public.git ComfyApp
cd ComfyApp
cp deployment.example.properties deployment.local.properties
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk
bash ./build-local.sh :app:testDebugUnitTest :app:assembleDebug
```

The app builds separate ARM64 phone and x86_64 emulator APKs under
`app/build/outputs/apk/debug`. The configured export task copies only ARM64.
Builds are debug-signed. The build helper reuses a locally configured key or an
existing Android debug key; if neither exists, it creates a standard local debug
key without overwriting anything. To update an existing installation, supply
the same signing certificate and a higher version code; never publish the key.

## Backend requirements

An existing ComfyUI installation, compatible model files, workflow-specific
custom nodes, and ComfyAppSecure are separate prerequisites. The optional
desktop controller requires Python 3.10 or newer and Tailscale for remote
control. Use
`python scripts/install_secure_node.py --comfy-root <ComfyUI-folder>` to copy
the bundled secure-node source without overwriting an existing installation;
install missing Python dependencies into ComfyUI's existing environment only.
Use `scripts/link_comfyui.bat` on Windows or `bash scripts/link_comfyui.sh` on
Linux to record the existing ComfyUI folder and Python runtime locally. On
Windows, run `scripts/link_comfyui.bat` once, then
`scripts/start_comfyui_control.vbs` to start the optional controller in the
background. It uses an installed Python 3.10+; set `launcher_python` in the
ignored `runtime.local.json` only when the normal Python command is not the one
you want. On Linux, run `bash scripts/start_comfyui_control.sh` in a terminal.
The controller binds to Tailscale when available and only stops a ComfyUI
process it can safely identify as its own. The optional APK download server is
started only after the configured APK exists.

Enter the laptop address in app Settings or provide build-time defaults in
`deployment.local.properties`. Existing saved phone settings take precedence.
For remote access, configure your own Tailscale network and server route.
The controller token is generated locally and entered in app Settings; never
commit or share it. No model download automation is provided because the exact
publisher revision/license for all referenced files is not established here.
Import models and third-party custom nodes from their publishers. Private assets
must remain outside this repository.

## Privacy and recovery

Do not add plaintext LoadImage/SaveImage/PreviewImage nodes to private graphs.
Encrypted requests and results depend on the secure node's lifetime and retention
policy. A server restart can make pending jobs unrecoverable. Waiting image jobs
are currently in memory and are not guaranteed to survive Android process death.
Keep local tokens, media, logs, model weights, caches, APKs, and benchmark output
out of Git. The repository ignore rules exclude these artifact classes.
