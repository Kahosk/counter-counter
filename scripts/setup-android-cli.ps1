# Android Development Setup for Cursor (No Android Studio)
# Run this script in PowerShell as Administrator or from your user directory

$ErrorActionPreference = "Stop"

Write-Host "=== Android CLI Setup for Cursor ===" -ForegroundColor Cyan
Write-Host ""

# 1. Check/Install JDK 17
Write-Host "Step 1: Checking for JDK 17..." -ForegroundColor Yellow
$javaVersion = $null
try {
    $javaVersion = java -version 2>&1
} catch {}
if (-not $javaVersion -or $javaVersion -notmatch "17") {
    Write-Host "  JDK 17 not found. Please install one of:" -ForegroundColor Red
    Write-Host "  - Eclipse Temurin: https://adoptium.net/temurin/releases/?version=17&os=windows"
    Write-Host "  - Microsoft Build: https://learn.microsoft.com/en-us/java/openjdk/download#openjdk-17"
    Write-Host ""
    Write-Host "  After installing, set JAVA_HOME to the JDK folder (e.g. C:\Program Files\Eclipse Adoptium\jdk-17)"
    Write-Host "  and add %JAVA_HOME%\bin to your PATH."
    exit 1
}
Write-Host "  JDK found: $javaVersion" -ForegroundColor Green

# 2. Android SDK directory
$sdkRoot = "$env:LOCALAPPDATA\Android\Sdk"
if (-not (Test-Path $sdkRoot)) {
    New-Item -ItemType Directory -Path $sdkRoot -Force | Out-Null
    Write-Host "  Created SDK directory: $sdkRoot"
}

# 3. Check for command-line tools
$cmdlineTools = "$sdkRoot\cmdline-tools\latest"
$sdkmanager = "$cmdlineTools\bin\sdkmanager.bat"

if (-not (Test-Path $sdkmanager)) {
    Write-Host ""
    Write-Host "Step 2: Android Command-Line Tools required." -ForegroundColor Yellow
    Write-Host "  1. Download from: https://developer.android.com/studio#command-line-tools-only"
    Write-Host "     (Get 'commandlinetools-win-*_latest.zip' - ~143 MB)"
    Write-Host "  2. Extract the zip"
    Write-Host "  3. Create this structure:"
    Write-Host "     $sdkRoot\cmdline-tools\latest\"
    Write-Host "     (Move the 'cmdline-tools' folder contents into 'latest')"
    Write-Host "  4. Re-run this script"
    Write-Host ""
    exit 1
}
Write-Host "  Command-line tools found" -ForegroundColor Green

# 4. Set environment for this session
$env:ANDROID_HOME = $sdkRoot
$env:ANDROID_SDK_ROOT = $sdkRoot
$env:PATH = "$sdkRoot\platform-tools;$sdkRoot\emulator;$sdkRoot\tools;$env:PATH"

# 5. Accept licenses (required for first-time setup)
Write-Host ""
Write-Host "Step 3: Accepting SDK licenses..." -ForegroundColor Yellow
$y = "y`n" * 10
$y | & $sdkmanager "--licenses" 2>&1 | Out-Null

# 6. Install required SDK components
Write-Host ""
Write-Host "Step 4: Installing SDK components (this may take several minutes)..." -ForegroundColor Yellow
# build-tools 34.0.0 is widely available; AGP will use it for compileSdk 35
$components = @(
    "platform-tools",
    "platforms;android-35",
    "build-tools;34.0.0",
    "emulator",
    "system-images;android-34;google_apis;x86_64"
)

foreach ($pkg in $components) {
    Write-Host "  Installing $pkg..."
    & $sdkmanager "--install" $pkg 2>&1 | Out-Null
}

# 7. Create AVD if it doesn't exist
$avdName = "CounterDevice"
$avdPath = "$env:USERPROFILE\.android\avd"
if (-not (Test-Path "$avdPath\$avdName.ini")) {
    Write-Host ""
    Write-Host "Step 5: Creating virtual device '$avdName'..." -ForegroundColor Yellow
    echo "no" | & "$sdkRoot\cmdline-tools\latest\bin\avdmanager.bat" create avd -n $avdName -k "system-images;android-34;google_apis;x86_64" -d "pixel_6" 2>&1 | Out-Null
    Write-Host "  AVD created" -ForegroundColor Green
} else {
    Write-Host "  AVD '$avdName' already exists" -ForegroundColor Green
}

Write-Host ""
Write-Host "=== Setup complete! ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Add these to your user environment variables (permanent):"
Write-Host "  ANDROID_HOME = $sdkRoot"
Write-Host "  Add to PATH: $sdkRoot\platform-tools; $sdkRoot\emulator"
Write-Host ""
Write-Host "To build and run from Cursor:"
Write-Host "  1. Open terminal in Cursor (Ctrl+`)"
Write-Host "  2. cd to project: cd counter-counter"
Write-Host "  3. Build: .\gradlew assembleDebug"
Write-Host "  4. Start emulator: emulator -avd $avdName"
Write-Host "  5. Install app: adb install -r app\build\outputs\apk\debug\app-debug.apk"
Write-Host ""
