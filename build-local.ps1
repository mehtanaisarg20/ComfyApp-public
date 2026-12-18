$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$configPath = Join-Path $root 'runtime.local.json'
$config = if (Test-Path -LiteralPath $configPath) { Get-Content -LiteralPath $configPath -Raw | ConvertFrom-Json } else { $null }
if ($config.java_home) { $env:JAVA_HOME = $config.java_home }
if ($config.android_sdk) {
    $env:ANDROID_HOME = $config.android_sdk
    $env:ANDROID_SDK_ROOT = $config.android_sdk
}
$gradleHomeSetting = $env:COMFYAPP_GRADLE_USER_HOME
$gradleHome = if ($gradleHomeSetting) {
    if ([IO.Path]::IsPathRooted($gradleHomeSetting)) { [IO.Path]::GetFullPath($gradleHomeSetting) }
    else { [IO.Path]::GetFullPath((Join-Path $root $gradleHomeSetting)) }
} else {
    Join-Path $root '.gradle-home'
}
$tempSetting = $env:COMFYAPP_TMPDIR
$tempRoot = if ($tempSetting) {
    if ([IO.Path]::IsPathRooted($tempSetting)) { [IO.Path]::GetFullPath($tempSetting) }
    else { [IO.Path]::GetFullPath((Join-Path $root $tempSetting)) }
} else {
    Join-Path $root 'tmp'
}
$env:GRADLE_USER_HOME = $gradleHome
$env:TEMP = $tempRoot
$env:TMP = $env:TEMP
New-Item -ItemType Directory -Force $env:TEMP | Out-Null
New-Item -ItemType Directory -Force $env:GRADLE_USER_HOME | Out-Null
Push-Location $root
try {
    & (Join-Path $root 'scripts/ensure_debug_keystore.ps1')
    if (-not $?) { throw 'Local debug keystore setup failed.' }
    & (Join-Path $root 'bootstrap-gradle.ps1')
    & .\gradlew.bat @args
    exit $LASTEXITCODE
} finally { Pop-Location }
