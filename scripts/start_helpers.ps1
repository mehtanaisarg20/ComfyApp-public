$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$runtimeFile = Join-Path $root 'runtime.local.json'
$config = if (Test-Path -LiteralPath $runtimeFile) {
    Get-Content -LiteralPath $runtimeFile -Raw | ConvertFrom-Json
} else {
    [pscustomobject]@{}
}

$pythonSetting = $config.launcher_python
if ($pythonSetting) {
    $pythonCommand = Get-Command $pythonSetting -ErrorAction SilentlyContinue
    if ($pythonCommand) { $python = $pythonCommand.Source }
    elseif (Test-Path -LiteralPath $pythonSetting -PathType Leaf) { $python = (Resolve-Path -LiteralPath $pythonSetting).Path }
    else { throw "Configured launcher_python was not found. Update runtime.local.json or install Python 3.10+." }
} else {
    $pythonCommand = Get-Command python.exe -ErrorAction SilentlyContinue
    if (-not $pythonCommand) { throw 'Python 3.10+ was not found. Install Python or set launcher_python in runtime.local.json.' }
    $python = $pythonCommand.Source
}

$version = & $python -c 'import sys; print(*sys.version_info[:2], sep=chr(46))'
$pythonExitCode = $LASTEXITCODE
if ($pythonExitCode -ne 0 -or $version -notmatch '^3\.(1[0-9]|[1-9][0-9])$') {
    throw 'The selected launcher Python must be version 3.10 or newer.'
}

Start-Process -FilePath $python -ArgumentList ('"' + (Join-Path $PSScriptRoot 'comfyui_control_server.py') + '"') -WorkingDirectory $root -WindowStyle Hidden

$apkSetting = if ($config.apk) { $config.apk } else { 'build/apks/ComfyApp-debug.apk' }
$apkPath = if ([IO.Path]::IsPathRooted($apkSetting)) { $apkSetting } else { Join-Path $root $apkSetting }
if (Test-Path -LiteralPath $apkPath -PathType Leaf) {
    Start-Process -FilePath $python -ArgumentList ('"' + (Join-Path $PSScriptRoot 'comfyapp_apk_download_server.py') + '"') -WorkingDirectory $root -WindowStyle Hidden
} else {
    Write-Warning 'APK download server skipped because the configured ComfyApp APK has not been built yet.'
}
