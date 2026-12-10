@echo off
setlocal
cd /d "%~dp0"

call build.bat
if errorlevel 1 exit /b 1

set "INSTALL_DIR=%LOCALAPPDATA%\Programs\Noted"
if not exist "%INSTALL_DIR%" mkdir "%INSTALL_DIR%"
copy /y noted.jar "%INSTALL_DIR%\noted.jar" >nul

(
  echo @echo off
  echo java -jar "%%~dp0noted.jar" %%*
)>"%INSTALL_DIR%\noted.bat"

powershell -NoProfile -ExecutionPolicy Bypass -Command "$p=[Environment]::GetEnvironmentVariable('Path','User'); $dirs=$p -split ';'; $dir=$env:INSTALL_DIR; if (($dirs | ForEach-Object { $_.TrimEnd('\') }) -notcontains $dir.TrimEnd('\')) { [Environment]::SetEnvironmentVariable('Path', (($p.TrimEnd(';')+';'+$dir).TrimStart(';')), 'User') }"
if errorlevel 1 (
  echo Error: Could not update your user PATH.
  exit /b 1
)

set "PATH=%INSTALL_DIR%;%PATH%"
echo.
echo Noted installed successfully.
echo Open a new Command Prompt and run: noted help
