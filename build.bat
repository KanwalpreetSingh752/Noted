@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo Error: Java JDK 17 or newer is required. javac was not found.
  exit /b 1
)

if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 exit /b 1

if exist noted.jar del noted.jar
jar --create --file noted.jar --main-class Noted -C out .
if errorlevel 1 (
  echo Error: Could not create noted.jar.
  exit /b 1
)

echo Built noted.jar
