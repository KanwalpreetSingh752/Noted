# Noted

**Noted** is a lightweight, portable command-line notes application for Windows.
It provides direct commands and an interactive terminal mode for creating,
viewing, editing, searching, exporting, and deleting notes.

Data is stored locally on the user's computer. The application does not use a
database server, account system, cloud service, or third-party Java library.

## Features

- Add, list, view, edit, and delete notes
- Case-insensitive title and content search
- Interactive mode and script-friendly command mode
- Stable UUID-based note IDs
- Created and updated timestamps
- Plain-text export for one note or all notes
- Local JSON persistence
- Atomic save behavior where the operating system supports it
- Input validation and ambiguous-ID protection
- JDK-only implementation and tests

## Technology

| Technology | Used for |
| --- | --- |
| Java 17 | Application language and runtime |
| JDK standard library | UUIDs, timestamps, collections, file I/O, JSON parsing, and JSON encoding |
| `java.nio` | JSON file storage and atomic file replacement |
| `java.io` / `java.util.Scanner` | Command-line input and output |
| JAR packaging | Distributing the app as one executable archive |
| Windows Batch | Build, install, and uninstall automation |
| PowerShell | Downloading the JAR and configuring the user `PATH` |
| GitHub Releases | Versioned JAR distribution |
| GitHub Pages or source hosting | Optional public access to the installer script |

No external Java packages or frameworks are required.

## Requirements

- Windows 10 or Windows 11
- Java 17 or newer
- Command Prompt or PowerShell
- Internet access for the one-line installation

Check Java:

```bat
java -version
javac -version
```

If Java is missing, install Microsoft OpenJDK 17:

```bat
winget install --id Microsoft.OpenJDK.17 --exact
```

Close and reopen Command Prompt after installing Java.

## Install without cloning

Open Command Prompt on a new Windows PC and run:

```bat
curl.exe -L https://raw.githubusercontent.com/KanwalpreetSingh752/Noted/main/install.ps1 -o %TEMP%\install-noted.ps1 && powershell -NoProfile -ExecutionPolicy Bypass -File %TEMP%\install-noted.ps1 -JarUrl https://github.com/KanwalpreetSingh752/Noted/releases/download/v1.0.0/noted.jar
```

The installer:

1. Downloads `noted.jar`
2. Installs it in `%LOCALAPPDATA%\Programs\Noted`
3. Creates a `noted.bat` launcher
4. Adds the installation directory to the current Windows user `PATH`

No Git clone and no administrator privileges are required.

Open a **new** Command Prompt so it loads the updated `PATH`, then verify the
installation:

```bat
noted help
```

## Install from source

Clone the repository and run the Windows installer from the project directory:

```bat
git clone https://github.com/KanwalpreetSingh752/Noted.git
cd Noted
install.bat
```

`install.bat` builds `noted.jar`, copies it to
`%LOCALAPPDATA%\Programs\Noted`, creates the launcher, and updates the user
`PATH`.

To uninstall:

```bat
uninstall.bat
```

## Quick start

```bat
noted add "Project ideas"
noted list
noted search project
noted help
```

Running `noted` without a command opens interactive mode:

```text
> help
> add
> list
> exit
```

When adding or editing a note, enter content line by line and finish with a
line containing only `.`.

## Command reference

| Command | Description |
| --- | --- |
| `noted` | Start interactive mode |
| `noted add "Title"` | Create a note and enter its content interactively |
| `noted list` | List notes with IDs, titles, and update timestamps |
| `noted view <id>` | Display one note; the ID may be its full value or an unambiguous prefix |
| `noted edit <id> "New title"` | Update a note title and content |
| `noted delete <id>` | Delete a note after matching its full ID or unambiguous prefix |
| `noted search <text>` | Search note titles and content without regard to letter case |
| `noted export <id\|all> [file]` | Export one note or every note to a plain-text file |
| `noted help` | Print command usage |

Example export:

```bat
noted export all
noted export 1234abcd .\backup.txt
```

The default export names are `notes-export.txt` for all notes and
`note-<id>.txt` for one note.

## Data storage

Notes are stored in:

```text
%USERPROFILE%\.terminal-notes\notes.json
```

The JSON file contains each note's UUID, title, content, and ISO-8601 created
and updated timestamps.

Saves use a temporary file and replace the previous JSON file atomically when
the operating system supports it. This reduces the risk of losing the complete
note file after an interrupted save. The storage directory is created
automatically on first use.

`noted` does not upload or synchronize note data.

## Project structure

```text
Noted/
|-- src/
|   |-- Noted.java           Application entry point
|   |-- TerminalNotes.java   Command dispatch and terminal interaction
|   |-- Note.java            Note model
|   `-- NoteStore.java       Persistence and note operations
|-- test/
|   `-- TerminalNotesTest.java
|-- install.bat              Build and install from source
|-- uninstall.bat            Remove the local installation
|-- install.ps1              Standalone PowerShell installer
`-- README.md
```

## Build and test

Compile the application:

```bat
javac -encoding UTF-8 -d out src\*.java
```

Run it directly:

```bat
java -cp out Noted help
```

Create the distributable JAR:

```bat
build.bat
```

Compile and run the JDK-only test suite:

```bat
javac -encoding UTF-8 -d out src\*.java
javac -encoding UTF-8 -cp out -d test-out test\TerminalNotesTest.java
java -cp out;test-out TerminalNotesTest
```

The tests cover CRUD operations, case-insensitive search, persistence across
store instances, JSON escaping and round trips, and text export.

## Security and privacy

- Notes remain in the user's local home directory
- No credentials, API keys, or account data are required
- No network service is used by the application itself
- The network download is used only during installation
- Unambiguous short IDs are derived from random UUID values
