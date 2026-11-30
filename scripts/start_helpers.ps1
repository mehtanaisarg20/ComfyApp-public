$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$config = Get-Content -LiteralPath (Join-Path $root 'runtime.local.json') -Raw | ConvertFrom-Json
$python = $config.launcher_python
if (-not $python) { $python = 'python' }
foreach ($script in @('comfyui_control_server.py', 'comfyapp_apk_download_server.py')) {
    Start-Process -FilePath $python -ArgumentList ('"' + (Join-Path $PSScriptRoot $script) + '"') -WorkingDirectory $root -WindowStyle Hidden
}
