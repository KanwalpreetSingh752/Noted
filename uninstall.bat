@echo off
setlocal

set "INSTALL_DIR=%LOCALAPPDATA%\Programs\Noted"

powershell -NoProfile -ExecutionPolicy Bypass -Command "$p=[Environment]::GetEnvironmentVariable('Path','User'); $dir=$env:INSTALL_DIR; if ($p) { $parts=$p -split ';' | Where-Object { $_ -and ($_.TrimEnd('\') -ne $dir.TrimEnd('\')) }; [Environment]::SetEnvironmentVariable('Path', ($parts -join ';'), 'User') }"
if exist "%INSTALL_DIR%" rmdir /s /q "%INSTALL_DIR%"

echo Noted removed. Close and reopen Command Prompt to refresh PATH.
