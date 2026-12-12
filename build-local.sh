#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [[ -z "${ANDROID_SDK_ROOT:-}" && -n "${ANDROID_HOME:-}" ]]; then export ANDROID_SDK_ROOT="$ANDROID_HOME"; fi
[[ -n "${JAVA_HOME:-}" ]] || { echo 'Set JAVA_HOME to JDK 17 before building.' >&2; exit 1; }
[[ -n "${ANDROID_HOME:-}" ]] || { echo 'Set ANDROID_HOME to an Android SDK with platform 35 and build-tools 35.0.0.' >&2; exit 1; }
export GRADLE_USER_HOME="${COMFYAPP_GRADLE_USER_HOME:-$root/.gradle-home}"
export TMPDIR="${COMFYAPP_TMPDIR:-$root/tmp}"
mkdir -p "$TMPDIR" "$GRADLE_USER_HOME"
sed -i 's/\r$//' "$root/gradlew"
bash "$root/scripts/ensure_debug_keystore.sh"
bash "$root/bootstrap-gradle.sh"
cd "$root"
exec bash ./gradlew "$@"
