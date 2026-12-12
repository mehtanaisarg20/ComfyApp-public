$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms

$repo = Split-Path $PSScriptRoot -Parent
$configPath = Join-Path $repo 'runtime.local.json'
$dialog = New-Object System.Windows.Forms.FolderBrowserDialog
$dialog.Description = 'Select the ComfyUI folder that contains main.py'
$dialog.ShowNewFolderButton = $false
if ($dialog.ShowDialog() -ne [System.Windows.Forms.DialogResult]::OK) { exit 0 }

$comfyRoot = (Resolve-Path -LiteralPath $dialog.SelectedPath).Path
$mainFile = Join-Path $comfyRoot 'main.py'
if (-not (Test-Path -LiteralPath $mainFile -PathType Leaf)) {
    [System.Windows.Forms.MessageBox]::Show(
        'That folder does not contain main.py. Select the ComfyUI source folder, not the ComfyUI.exe file.',
        'ComfyUI folder not recognized', 'OK', 'Warning'
    ) | Out-Null
    exit 1
}

$parent = Split-Path $comfyRoot -Parent
$pythonCandidates = @(
    (Join-Path $comfyRoot 'python_embeded/python.exe'),
    (Join-Path $parent 'python_embeded/python.exe'),
    (Join-Path $comfyRoot '.venv/Scripts/python.exe'),
    (Join-Path $comfyRoot 'venv/Scripts/python.exe'),
    (Join-Path $comfyRoot '.venv/bin/python'),
    (Join-Path $comfyRoot 'venv/bin/python')
)
$python = $pythonCandidates | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1

if (-not $python) {
    $fileDialog = New-Object System.Windows.Forms.OpenFileDialog
    $fileDialog.Title = 'Choose the Python interpreter used by ComfyUI'
    $fileDialog.Filter = 'Python executable (python.exe)|python.exe|All files (*.*)|*.*'
    if ($fileDialog.ShowDialog() -ne [System.Windows.Forms.DialogResult]::OK) { exit 1 }
    $python = $fileDialog.FileName
}

if (Test-Path -LiteralPath $configPath -PathType Leaf) {
    $config = Get-Content -LiteralPath $configPath -Raw | ConvertFrom-Json
} else {
    $config = [pscustomobject]@{}
}
$config | Add-Member -MemberType NoteProperty -Name comfy_root -Value $comfyRoot.Replace('\', '/') -Force
$config | Add-Member -MemberType NoteProperty -Name comfy_python -Value $python.Replace('\', '/') -Force
$json = $config | ConvertTo-Json -Depth 20
[System.IO.File]::WriteAllText($configPath, $json + [Environment]::NewLine, (New-Object System.Text.UTF8Encoding($false)))

[System.Windows.Forms.MessageBox]::Show(
    "ComfyUI is linked locally.`n`nFolder: $comfyRoot`nPython: $python`n`nNow start start_comfyui_control.vbs. The phone can then connect and launch this runtime.",
    'ComfyUI linked', 'OK', 'Information'
) | Out-Null
