# ComfyApp

Android controller for ComfyUI image and experimental video-edit workflows.
Source and generated media use the ComfyAppSecure encrypted transport. Pixels
necessarily exist in RAM/VRAM during inference; this is not protection against
inspection of a live process.

## Configure and build

See [CONFIGURATION.md](CONFIGURATION.md). Copy the sanitized example files to
their ignored local counterparts and point them at your existing installation.
Use JDK 17, Android SDK 35, and the pinned Gradle wrapper. Dependencies are
resolved through Google Maven and Maven Central.

```powershell
powershell -File .\build-local.ps1 :app:testDebugUnitTest :app:assembleDebug
```

Separate ARM64 phone and x86_64 emulator APKs are written under
`app/build/outputs/apk/debug`. The configured export task copies only ARM64.
Keep your original signing key locally to retain in-place upgrade compatibility.

## Backend requirements

An existing ComfyUI installation, compatible model files, required custom nodes,
and ComfyAppSecure must be installed separately. Configure its location and
Python runtime in `runtime.local.json`. The optional desktop helpers can be
started with `scripts/start_comfyui_control.vbs`.

Enter the laptop address in app Settings or provide build-time defaults in
`deployment.local.properties`. Existing saved phone settings take precedence.
For remote access, configure your own Tailscale network and server route.
The controller token is generated locally and entered in app Settings; never
commit or share it. Model-download automation and universal backend installation
are not included in this source snapshot. Private assets must be imported locally.

## Privacy and recovery

Do not add plaintext LoadImage/SaveImage/PreviewImage nodes to private graphs.
Encrypted requests and results depend on the secure node's lifetime and retention
policy. A server restart can make pending jobs unrecoverable. Waiting image jobs
are currently in memory and are not guaranteed to survive Android process death.
Keep local tokens, media, logs, model weights, caches, APKs, and benchmark output
out of Git. The repository ignore rules exclude these artifact classes.
