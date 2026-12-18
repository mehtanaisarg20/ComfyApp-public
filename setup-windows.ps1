param(
    [switch]$SkipBuild
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$runtimeFile = Join-Path $root 'runtime.local.json'
$deploymentFile = Join-Path $root 'deployment.local.properties'

function Copy-TemplateIfMissing([string]$Template, [string]$Destination) {
    if (-not (Test-Path -LiteralPath $Destination)) {
        Copy-Item -LiteralPath (Join-Path $root $Template) -Destination $Destination
        Write-Host "Created local config: $(Split-Path $Destination -Leaf)"
    }
}

Copy-TemplateIfMissing 'runtime.example.json' $runtimeFile
Copy-TemplateIfMissing 'deployment.example.properties' $deploymentFile
$runtime = Get-Content -LiteralPath $runtimeFile -Raw | ConvertFrom-Json

$javaCandidates = @(@($runtime.java_home, $env:JAVA_HOME) | Where-Object { $_ })
$javaCommand = Get-Command java.exe -ErrorAction SilentlyContinue
if ($javaCommand) {
    $javaCandidates = @($javaCandidates) + @(Split-Path (Split-Path $javaCommand.Source -Parent) -Parent)
}
$javaHome = $null
foreach ($candidate in ($javaCandidates | Select-Object -Unique)) {
    $javaExe = Join-Path $candidate 'bin\java.exe'
    $releaseFile = Join-Path $candidate 'release'
    if (-not (Test-Path -LiteralPath $javaExe -PathType Leaf) -or
        -not (Test-Path -LiteralPath $releaseFile -PathType Leaf)) { continue }
    $release = Get-Content -LiteralPath $releaseFile -Raw
    if ($release -match '(?m)^JAVA_VERSION="17(?:[.+-]|\")') {
        $javaHome = (Resolve-Path -LiteralPath $candidate).Path
        break
    }
}
if (-not $javaHome) {
    throw 'JDK 17 was not found. Install a JDK 17 distribution, set JAVA_HOME, and rerun this script.'
}

$sdkCandidates = @($runtime.android_sdk, $env:ANDROID_HOME, $env:ANDROID_SDK_ROOT)
$localProperties = Join-Path $root 'local.properties'
if (Test-Path -LiteralPath $localProperties) {
    $sdkLine = Get-Content -LiteralPath $localProperties | Where-Object { $_ -match '^\s*sdk\.dir\s*=' } | Select-Object -First 1
    if ($sdkLine) {
        $sdkValue = ($sdkLine -split '=', 2)[1].Trim().Replace('\\', '\').Replace('\:', ':')
        $sdkCandidates += $sdkValue
    }
}
if ($env:LOCALAPPDATA) { $sdkCandidates += (Join-Path $env:LOCALAPPDATA 'Android\Sdk') }
$sdkRoot = $null
foreach ($candidate in ($sdkCandidates | Where-Object { $_ } | Select-Object -Unique)) {
    if ((Test-Path -LiteralPath (Join-Path $candidate 'platforms\android-35\android.jar')) -and
        (Test-Path -LiteralPath (Join-Path $candidate 'build-tools\34.0.0\aapt.exe'))) {
        $sdkRoot = (Resolve-Path -LiteralPath $candidate).Path
        break
    }
}
if (-not $sdkRoot) {
    throw 'Android SDK platform 35 and Build Tools 34.0.0 were not found. Set ANDROID_HOME to an installed SDK, then install platforms;android-35 and build-tools;34.0.0 with sdkmanager.'
}

$runtimeChanged = $false
if (-not $runtime.java_home) {
    $runtime | Add-Member -MemberType NoteProperty -Name java_home -Value $javaHome -Force
    $runtimeChanged = $true
}
if (-not $runtime.android_sdk) {
    $runtime | Add-Member -MemberType NoteProperty -Name android_sdk -Value $sdkRoot -Force
    $runtimeChanged = $true
}
if ($runtimeChanged) {
    $json = $runtime | ConvertTo-Json -Depth 20
    [IO.File]::WriteAllText($runtimeFile, $json + [Environment]::NewLine, [Text.UTF8Encoding]::new($false))
}

$env:JAVA_HOME = $javaHome
$env:ANDROID_HOME = $sdkRoot
$env:ANDROID_SDK_ROOT = $sdkRoot
Write-Host "Using JDK 17 and Android SDK at the configured local locations."
Write-Host 'Private ComfyUI models and user data are not downloaded or copied by setup.'

if ($SkipBuild) {
    Write-Host 'Setup checks passed. Build with: powershell -ExecutionPolicy Bypass -File .\build-local.ps1 :app:testDebugUnitTest :app:assembleDebug'
    exit 0
}

& powershell.exe -NoProfile -ExecutionPolicy Bypass -File (Join-Path $root 'build-local.ps1') ':app:testDebugUnitTest' ':app:assembleDebug'
if ($LASTEXITCODE -ne 0) { throw "Build or tests failed with exit code $LASTEXITCODE." }
$apk = Join-Path $root 'build\apks\ComfyApp-debug.apk'
if (-not (Test-Path -LiteralPath $apk -PathType Leaf)) {
    throw "Build completed but the expected ARM64 APK was not found: $apk"
}
Write-Host "Ready to install on an ARM64 Android phone: $apk"
if (Get-Command adb.exe -ErrorAction SilentlyContinue) {
    Write-Host 'With USB debugging enabled and a phone connected, install with: adb install -r build\apks\ComfyApp-debug.apk'
}
