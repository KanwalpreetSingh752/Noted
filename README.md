# noted

A small Java 17 command-line notes app. It uses only the JDK and stores notes in
`~/.terminal-notes/notes.json`.

## Install on Windows

From the project directory, open Command Prompt and run:

```bat
install.bat
```

This compiles the app, installs it under `%LOCALAPPDATA%\Programs\Noted`, and
adds that folder to your user `PATH`. Open a new Command Prompt, then run:

```bat
noted help
noted list
```

To remove it:

```bat
uninstall.bat
```

## Install without cloning

After `noted.jar` is uploaded to a public URL, a user can run this single
PowerShell command:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -Command "irm 'https://example.com/install.ps1' -OutFile $env:TEMP\install-noted.ps1; & $env:TEMP\install-noted.ps1 -JarUrl 'https://example.com/noted.jar'"
```

Both URLs must be HTTPS and public. The script does not require Git or
administrator access, but Java 17 or newer must already be installed.

## Build and run

```bat
javac -encoding UTF-8 -d out src\*.java
java -cp out Noted
java -cp out Noted help
```

## Commands

```text
noted add "Title"
noted list
noted view <id>
noted edit <id> "New title"
noted delete <id>
noted search <text>
noted export <id|all> [file]
noted help
```

Running `Noted` without a command starts interactive mode. In add/edit mode,
enter content line by line and finish with a line containing only `.`.

The save file is written atomically where the operating system supports atomic
file moves. Invalid or ambiguous note IDs are reported without changing stored data.
