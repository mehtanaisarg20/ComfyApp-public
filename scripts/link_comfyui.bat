@echo off
setlocal
set "SCRIPT_DIR=%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT_DIR%link_comfyui.ps1"
if errorlevel 1 (
  echo.
  echo Could not link ComfyUI. Check the selected folder and Python interpreter.
  pause
)
endlocal
