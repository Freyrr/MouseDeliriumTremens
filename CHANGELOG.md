# Changelog

## 1.0.1 – new icon

- New icon: a dazed, trembling little mouse with cross-eyed, sleepy eyes and stars around its head. Used for the EXE (16–256 px), the project page and the README.
- Documentation states the actual size: under 100 KB for the Windows EXE, about 7 KB for the JAR.
- No changes to the program's behaviour.

## 1.0.0 – first release

MouseDeliriumTremens keeps the computer awake by moving the mouse pointer one pixel up and back at regular intervals. The screen does not lock and the PC does not go to sleep, and no admin rights are needed.

### Downloads
- **`MouseDeliriumTremens-windows.zip`**: `MouseDeliriumTremens.exe` (runs hidden, one instance only, moves every 2 minutes, 24/7), `README.docx` with the step-by-step Task Scheduler setup, `logging.properties` and `LICENSE`.
- **`MouseDeliriumTremens.jar`**: cross-platform JAR (every 3 minutes, 8:00–18:59 by default).

### Highlights
- Moves the pointer only when you are not using the mouse: if it moved since the last check, that round is skipped.
- Active hours can cross midnight (e.g. `start.hour=22`, `end.hour=6`).
- Invalid or out-of-range settings are logged and replaced by the defaults instead of stopping the program.
- Keeps running when the pointer position is temporarily unavailable (e.g. while the workstation is locked).
- Writes start, stop, warnings and errors to `%TEMP%\mouse-debug.log` when `logging.properties` sits next to the EXE/JAR.

### Requirements
- Java 8 or newer installed (the EXE uses the JRE found via `JAVA_HOME` or `PATH`).

### Configuration
`-Dmouse.sleep.millis`, `-Dmouse.start.hour`, `-Dmouse.end.hour` on the command line, or in `MouseDeliriumTremens.l4j.ini` next to the EXE; see the [README](README.md#configuration).

### Known limitations
- The EXE is not code-signed, so Windows SmartScreen or antivirus software may warn the first time it runs.
