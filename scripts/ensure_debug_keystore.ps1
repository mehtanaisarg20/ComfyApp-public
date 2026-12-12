$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$deployment = Join-Path $root 'deployment.local.properties'
$configured = $null
if (Test-Path -LiteralPath $deployment) {
    $line = Get-Content -LiteralPath $deployment | Where-Object { $_ -match '^\s*debug\.keystore\s*=' } | Select-Object -First 1
    if ($line) { $configured = ($line -split '=', 2)[1].Trim() }
}
if ($configured) {
    $key = if ([IO.Path]::IsPathRooted($configured)) { $configured } else { Join-Path $root $configured }
    if (-not (Test-Path -LiteralPath $key -PathType Leaf)) { throw "Configured signing key does not exist; refusing to generate or replace it: $key" }
    exit 0
}
$homeAndroid = Join-Path $env:USERPROFILE '.android'
$key = Join-Path $homeAndroid 'debug.keystore'
if (Test-Path -LiteralPath $key -PathType Leaf) { exit 0 }
$keytool = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/keytool.exe' } else { (Get-Command keytool.exe -ErrorAction SilentlyContinue).Source }
if (-not $keytool -or -not (Test-Path -LiteralPath $keytool -PathType Leaf)) { throw 'JDK 17 keytool was not found; set JAVA_HOME before building.' }
New-Item -ItemType Directory -Force -Path $homeAndroid | Out-Null
& $keytool -genkeypair -keystore $key -storepass android -keypass android -alias androiddebugkey -dname 'CN=Android Debug,O=Android,C=US' -keyalg RSA -validity 10000
if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath $key -PathType Leaf)) { throw 'Could not create the local debug signing key.' }
