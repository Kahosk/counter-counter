# Android Development in Cursor (No Android Studio)

You can build and run this Android app entirely from Cursor using command-line tools and an optional extension.

## What You Need

| Component | Size | Purpose |
|-----------|------|---------|
| **JDK 17** | ~180 MB | Required for Gradle/Android builds |
| **Android Command-Line Tools** | ~143 MB | SDK manager, build tools, emulator |
| **Android for VS Code** (extension) | - | Optional: debugging, logcat, device picker |

## Quick Setup

### 1. Install JDK 17

Download and install one of:
- **Eclipse Temurin**: https://adoptium.net/temurin/releases/?version=17&os=windows
- **Microsoft Build of OpenJDK**: https://learn.microsoft.com/en-us/java/openjdk/download#openjdk-17

Then set `JAVA_HOME`:
- Windows: `System Properties → Environment Variables → New`
- `JAVA_HOME` = `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot` (or your install path)
- Add `%JAVA_HOME%\bin` to your PATH

### 2. Install Android Command-Line Tools

1. Go to https://developer.android.com/studio#command-line-tools-only
2. Download **commandlinetools-win-*_latest.zip** (~143 MB)
3. Extract it
4. Create this folder structure:
   ```
   %LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest\
   ```
5. Move the contents of the extracted `cmdline-tools` folder (bin, lib, NOTICE.txt, source.properties) into the `latest` folder

### 3. Run the Setup Script

In PowerShell, from the project root:

```powershell
.\scripts\setup-android-cli.ps1
```

This installs platform-tools, build-tools, emulator, and creates a virtual device.

### 4. Set Environment Variables (Permanent)

Add to your user environment variables:
- `ANDROID_HOME` = `C:\Users\<YourUser>\AppData\Local\Android\Sdk`
- Add to PATH: `%ANDROID_HOME%\platform-tools` and `%ANDROID_HOME%\emulator`

---

## Cursor Extension (Optional but Recommended)

1. Open Cursor
2. Press `Ctrl+Shift+X` to open Extensions
3. Search for **"Android"** or **"Android for VS Code"** (by adelphes)
4. Install it

This gives you:
- Device/emulator picker in the status bar
- Logcat viewer
- Debugging with breakpoints
- Run/deploy buttons

**Note**: The extension does NOT build the app—you still build via Gradle in the terminal. It handles deploying and debugging.

---

## Build & Run from Cursor

### Build the app
```powershell
.\gradlew assembleDebug
```

### Start the emulator
```powershell
emulator -avd CounterDevice
```
(Wait for the emulator to fully boot)

### Install and run
```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Or use the **Android for VS Code** extension's Run/Debug buttons after building.

---

## Using a Physical Phone Instead

1. Enable **Developer options** on your phone (tap Build Number 7 times in Settings → About)
2. Enable **USB debugging** in Developer options
3. Connect via USB
4. Run `adb devices` to verify
5. `adb install -r app\build\outputs\apk\debug\app-debug.apk`
