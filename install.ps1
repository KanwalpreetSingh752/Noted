param(
    [Parameter(Mandatory = $false)]
    [string]$JarUrl = "https://github.com/KanwalpreetSingh752/Noted/releases/download/v1.0.0/noted.jar"
)

$ErrorActionPreference = "Stop"
$installDir = Join-Path $env:LOCALAPPDATA "Programs\Noted"

if ([string]::IsNullOrWhiteSpace($JarUrl)) {
    $jar = Join-Path $PSScriptRoot "noted.jar"
    if (-not (Test-Path $jar)) {
        throw "JarUrl is required when install.ps1 is downloaded or run outside the project directory."
    }
} else {
    $jar = Join-Path ([System.IO.Path]::GetTempPath()) "noted-$([guid]::NewGuid()).jar"
    Invoke-WebRequest -Uri $JarUrl -OutFile $jar
}

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    if (Get-Command winget -ErrorAction SilentlyContinue) {
        winget install --id Microsoft.OpenJDK.17 --exact --accept-package-agreements --accept-source-agreements --silent
        if ($LASTEXITCODE -ne 0) {
            throw "Java 17 could not be installed automatically. Install it from https://learn.microsoft.com/java/openjdk/download"
        }

        $env:Path = [Environment]::GetEnvironmentVariable("Path", "Machine") + ";" +
            [Environment]::GetEnvironmentVariable("Path", "User")
    }
}

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "Java 17 or newer is required. Reopen PowerShell after installing Java and retry."
}

New-Item -ItemType Directory -Force -Path $installDir | Out-Null
Copy-Item -Force $jar (Join-Path $installDir "noted.jar")

$launcher = Join-Path $installDir "noted.bat"
@"
@echo off
java -jar "%~dp0noted.jar" %*
"@ | Set-Content -Encoding ASCII $launcher

$userPath = [Environment]::GetEnvironmentVariable("Path", "User")
$pathParts = @($userPath -split ';' | Where-Object { $_ })
if ($pathParts -notcontains $installDir) {
    $newUserPath = (($pathParts + $installDir) -join ';')
    [Environment]::SetEnvironmentVariable("Path", $newUserPath, "User")
}

$env:Path = "$installDir;$env:Path"
Write-Host "Noted installed successfully."
Write-Host "Open a new Command Prompt and run: noted help"
