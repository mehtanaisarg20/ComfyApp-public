#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
jar="$root/gradle/wrapper/gradle-wrapper.jar"
expected='2DB75C40782F5E8BA1FC278A5574BAB070ADCCB2D21CA5A6E5ED840888448046'
url='https://raw.githubusercontent.com/gradle/gradle/v8.10.2/gradle/wrapper/gradle-wrapper.jar'
if [[ -f "$jar" ]]; then
  actual="$(sha256sum "$jar" | awk '{print toupper($1)}')"
  [[ "$actual" == "$expected" ]] || { echo "Unexpected Gradle wrapper JAR checksum: $jar" >&2; exit 1; }
  exit 0
fi
tmp="$jar.download"
trap 'rm -f "$tmp"' EXIT
if command -v curl >/dev/null 2>&1; then
  curl --fail --location --retry 3 --output "$tmp" "$url"
elif command -v wget >/dev/null 2>&1; then
  wget --tries=3 --output-document="$tmp" "$url"
else
  echo 'Install curl or wget to download the pinned Gradle wrapper.' >&2
  exit 1
fi
actual="$(sha256sum "$tmp" | awk '{print toupper($1)}')"
[[ "$actual" == "$expected" ]] || { echo 'Gradle wrapper JAR checksum mismatch.' >&2; exit 1; }
mv "$tmp" "$jar"
