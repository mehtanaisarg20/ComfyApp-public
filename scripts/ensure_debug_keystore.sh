#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
configured=""
if [[ -f "$root/deployment.local.properties" ]]; then
  configured="$(sed -n 's/^[[:space:]]*debug\.keystore[[:space:]]*=[[:space:]]*//p' "$root/deployment.local.properties" | head -n 1)"
fi
if [[ -n "$configured" ]]; then
  [[ "$configured" = /* ]] || configured="$root/$configured"
  [[ -f "$configured" ]] || { echo "Configured signing key does not exist; refusing to generate or replace it: $configured" >&2; exit 1; }
  exit 0
fi
key="${HOME:?HOME is not set}/.android/debug.keystore"
[[ -f "$key" ]] && exit 0
keytool="${JAVA_HOME:+$JAVA_HOME/bin/keytool}"
keytool="${keytool:-keytool}"
command -v "$keytool" >/dev/null 2>&1 || [[ -x "$keytool" ]] || { echo 'JDK 17 keytool was not found; set JAVA_HOME before building.' >&2; exit 1; }
mkdir -p "$(dirname "$key")"
"$keytool" -genkeypair -keystore "$key" -storepass android -keypass android -alias androiddebugkey -dname 'CN=Android Debug,O=Android,C=US' -keyalg RSA -validity 10000
[[ -f "$key" ]] || { echo 'Could not create the local debug signing key.' >&2; exit 1; }
