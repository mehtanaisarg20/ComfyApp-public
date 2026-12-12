$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$configPath = Join-Path $root 'runtime.local.json'
$config = if (Test-Path -LiteralPath $configPath) { Get-Content -LiteralPath $configPath -Raw | ConvertFrom-Json } else { $null }
if ($config.java_home) { $env:JAVA_HOME = $config.java_home }
if ($config.android_sdk) {
    $env:ANDROID_HOME = $config.android_sdk
    $env:ANDROID_SDK_ROOT = $config.android_sdk
}
$env:GRADLE_USER_HOME = Join-Path $root '.gradle-home'
$env:TEMP = Join-Path $root 'tmp'
$env:TMP = $env:TEMP
New-Item -ItemType Directory -Force $env:TEMP | Out-Null
Push-Location $root
try {
    & (Join-Path $root 'scripts/ensure_debug_keystore.ps1')
    if (-not $?) { throw 'Local debug keystore setup failed.' }
    & (Join-Path $root 'bootstrap-gradle.ps1')
    & .\gradlew.bat @args
    exit $LASTEXITCODE
} finally { Pop-Location }
