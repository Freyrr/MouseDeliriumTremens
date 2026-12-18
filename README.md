<p align="center"><img src="icon/MouseDeliriumTremens.svg" width="128" alt="MouseDeliriumTremens icon"></p>

# MouseDeliriumTremens

[![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
[![Java 8+](https://img.shields.io/badge/java-8%2B-blue.svg)](https://adoptium.net/)
[![Latest release](https://img.shields.io/github/v/release/Freyrr/MouseDeliriumTremens?include_prereleases)](https://github.com/Freyrr/MouseDeliriumTremens/releases/latest)

**Keep your PC awake without admin rights.** 🌐 Project page: https://freyrr.github.io/MouseDeliriumTremens/

## Description
MouseDeliriumTremens is a lightweight utility that prevents your computer from entering sleep mode or activating the screensaver by simulating imperceptible mouse movement at regular intervals. This tool is particularly useful in environments where you have limited administrative privileges or restricted control over system settings.

## Features
- Simulates minimal mouse movement with imperceptible oscillation (±1 pixel)
- Stays out of your way: skips the movement when you have used the mouse since the last check
- Prevents system sleep mode and screensaver activation
- Runs silently in the background (no visible windows)
- Extremely lightweight: under 100 KB for the Windows EXE and about 7 KB for the JAR, with no dependencies beyond Java and near-zero CPU and memory usage
- Configurable movement interval and active hours
- Screen boundary detection to prevent cursor from going off-screen
- Single instance enforcement in the Windows EXE (prevents multiple copies from running)
- Windows executable (EXE) available for easy deployment

## How It Works
The application works by:
1. Getting the current mouse cursor position
2. Moving the mouse by 1 pixel vertically in alternating directions (+1/-1)
3. Repeating this process at configurable intervals (2 minutes in the EXE, 3 minutes in the plain JAR)
4. Running only within the configured active hours (24/7 in the EXE, 8:00–18:59 in the plain JAR)
5. The oscillating movement prevents reaching screen edges and is barely noticeable to the user

## Use Cases
- Working on computers with restricted administrative access
- Environments where system policies prevent changing power settings
- Maintaining system activity during long-running processes
- Keeping remote desktop connections active
- Preventing screen locks during presentations
- Automated systems that need to stay active

## Requirements
- Java Runtime Environment (JRE 8 or higher)
- Works on Windows, macOS, and Linux (macOS: grant Java the Accessibility permission; Linux: requires an X11 session, Wayland blocks synthetic mouse input)
- No administrative privileges needed for basic operation

## Installation

### Option 1: Windows Executable (Recommended for Windows)
1. Download [MouseDeliriumTremens-windows.zip](https://github.com/Freyrr/MouseDeliriumTremens/releases/latest/download/MouseDeliriumTremens-windows.zip). It contains `MouseDeliriumTremens.exe`, `README.docx` (the step-by-step Task Scheduler guide with screenshots), `logging.properties` and `LICENSE`
2. Unzip it to a convenient location
3. Double-click to run, or configure with Task Scheduler for automatic startup

### Option 2: JAR File (Cross-platform)
1. Ensure Java 8 or higher is installed
2. Download [MouseDeliriumTremens.jar](https://github.com/Freyrr/MouseDeliriumTremens/releases/latest/download/MouseDeliriumTremens.jar) from the latest release
3. Run with: `java -jar MouseDeliriumTremens.jar`

## Building from Source

### Prerequisites
- Java Development Kit (JDK) 9 or higher (the program itself runs on Java 8)
- Apache Maven 3.x

### Build Steps
```bash
# Clone the repository
git clone https://github.com/Freyrr/MouseDeliriumTremens.git
cd MouseDeliriumTremens

# Build with Maven
mvn clean package

# The JAR will be created in target/MouseDeliriumTremens.jar
```

### Creating Windows Executable
1. Install [Launch4j](https://launch4j.sourceforge.net/)
2. Open Launch4j and load `launch4j_config/launch4j_config_file.xml`
3. Click the Build button (gear icon)

The EXE is created in `target/MouseDeliriumTremens.exe` (paths in the config are relative to the config file).

To build all release files at once (`MouseDeliriumTremens.jar` and `MouseDeliriumTremens-windows.zip` in `target/release`), run `build-release.ps1` in PowerShell. It needs Maven and Launch4j (default path `C:\Program Files (x86)\Launch4j`, or pass `-Launch4j <path to launch4jc.exe>`).

## Configuration

The application supports runtime configuration via Java system properties:

### Movement Interval
```bash
# Set interval to 120 seconds (2 minutes)
java -Dmouse.sleep.millis=120000 -jar MouseDeliriumTremens.jar
```

### Active Hours
```bash
# Active from 8 AM to 6 PM
java -Dmouse.start.hour=8 -Dmouse.end.hour=18 -jar MouseDeliriumTremens.jar
```

### Combined Configuration
```bash
java -Dmouse.sleep.millis=120000 -Dmouse.start.hour=0 -Dmouse.end.hour=23 -jar MouseDeliriumTremens.jar
```

### Windows EXE
The EXE has its settings built in (see the table below). To change them, create a file named `MouseDeliriumTremens.l4j.ini` next to the EXE with one option per line; these override the built-in values:
```
-Dmouse.sleep.millis=60000
-Dmouse.start.hour=8
-Dmouse.end.hour=18
```

### Notes
Both hours are inclusive. If the start hour is greater than the end hour the interval crosses midnight (e.g. `-Dmouse.start.hour=22 -Dmouse.end.hour=6` means 22:00–6:59). Invalid values are logged and replaced by the defaults.

### Logging
If `logging.properties` is in the working directory or next to the EXE/JAR, start, stop, warnings and errors are written to `mouse-debug.log` in the temp folder (`%TEMP%` on Windows). Set `com.ftsoft.mdt.level=FINE` in that file to log every movement.

### Default Values

| Property | Plain JAR | Windows EXE (set by Launch4j) |
|---|---|---|
| `mouse.sleep.millis` | 180000 (3 min) | 120000 (2 min) |
| `mouse.start.hour` | 8 | 0 |
| `mouse.end.hour` (inclusive) | 18 | 23 |

## Windows Task Scheduler Setup

To run automatically when you sign in:

1. Open Task Scheduler (`taskschd.msc`)
2. Create a new task (not basic task)
3. Configure:
   - **General**: "Run only when user is logged on" (the program must run inside your desktop session to move the mouse; a task running "whether user is logged on or not" has no visible desktop and cannot move your cursor)
   - **Triggers**: "At log on"
   - **Actions**: Start program → full path of `MouseDeliriumTremens.exe`
   - **Conditions**: Uncheck "Start only if on AC power"
   - **Settings**: Uncheck "Stop the task if it runs longer than"

The `README.docx` in the Windows zip shows each step with screenshots.

## Running Hidden on Windows

The Windows EXE is configured to run without showing any windows (GUI header type). 

For JAR files, use `javaw.exe` instead of `java.exe`:
```cmd
javaw -jar MouseDeliriumTremens.jar
```

## Stopping the Application

### Windows
The EXE starts Java (`javaw.exe`) and then closes itself, so `taskkill /IM MouseDeliriumTremens.exe` finds nothing to stop. Stop the Java process running MouseDeliriumTremens instead (EXE or JAR):
```powershell
Get-CimInstance Win32_Process -Filter "Name='javaw.exe'" | Where-Object CommandLine -like '*MouseDeliriumTremens*' | Invoke-CimMethod -MethodName Terminate
```
Or, in Task Manager → Details, end the `javaw.exe` process.

### Linux/macOS
```bash
# Find the process
ps aux | grep MouseDeliriumTremens

# Kill the process
kill <PID>
```

## Disclaimer
This tool is intended for legitimate use cases where users need to maintain system activity. Please ensure you comply with your organization's policies regarding the use of such utilities.

## Note
This is a utility created for specific use cases where standard power management controls are not accessible. Use responsibly and in accordance with your workplace policies.

## License
Released under the [MIT License](LICENSE).
