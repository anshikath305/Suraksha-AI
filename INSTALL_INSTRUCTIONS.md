# How to Install SurakshaAI APK

## Method 1: Using ADB (Android Debug Bridge) - Recommended for Developers

### Prerequisites:
1. Enable **Developer Options** on your Android device:
   - Go to **Settings** → **About Phone**
   - Tap **Build Number** 7 times
   - You'll see "You are now a developer!"

2. Enable **USB Debugging**:
   - Go to **Settings** → **Developer Options**
   - Enable **USB Debugging**
   - Connect your device via USB

### Installation Steps:

#### Option A: Using Gradle (Easiest)
```bash
# From the project root directory
cd suraksha_ai
.\gradlew.bat installDebug
```

#### Option B: Using ADB directly
```bash
# Navigate to Android SDK platform-tools
cd C:\Users\Dell\AppData\Local\Android\Sdk\platform-tools

# Install the APK
.\adb.exe install "D:\AppsAND_STD\AppProj\suraksha_ai\suraksha_ai\app\build\outputs\apk\debug\app-debug.apk"

# Or if you want to replace existing installation
.\adb.exe install -r "D:\AppsAND_STD\AppProj\suraksha_ai\suraksha_ai\app\build\outputs\apk\debug\app-debug.apk"
```

#### Check if device is connected:
```bash
cd C:\Users\Dell\AppData\Local\Android\Sdk\platform-tools
.\adb.exe devices
```
You should see your device listed. If not, check USB debugging is enabled.

---

## Method 2: Direct File Transfer (For Non-Developers)

### Steps:
1. **Copy APK to your device:**
   - Connect your Android device to computer via USB
   - Copy the APK file from:
     ```
     D:\AppsAND_STD\AppProj\suraksha_ai\suraksha_ai\app\build\outputs\apk\debug\app-debug.apk
     ```
   - Paste it to your device's **Downloads** folder or any accessible location

2. **Enable Unknown Sources:**
   - Go to **Settings** → **Security** (or **Apps** → **Special Access**)
   - Enable **Install Unknown Apps** or **Unknown Sources**
   - Select the file manager app you'll use (e.g., Files, My Files)

3. **Install the APK:**
   - Open **Files** or **My Files** app on your device
   - Navigate to **Downloads** folder
   - Tap on `app-debug.apk`
   - Tap **Install**
   - Wait for installation to complete
   - Tap **Open** to launch the app

---

## Method 3: Using Android Studio

1. Open the project in Android Studio
2. Connect your device via USB (with USB debugging enabled)
3. Click the **Run** button (green play icon) or press `Shift + F10`
4. Select your device from the device list
5. Android Studio will automatically build and install the app

---

## Troubleshooting

### ADB not found:
- Add ADB to your PATH:
  - Add `C:\Users\Dell\AppData\Local\Android\Sdk\platform-tools` to your system PATH
  - Or use the full path: `C:\Users\Dell\AppData\Local\Android\Sdk\platform-tools\adb.exe`

### Device not detected:
- Make sure USB debugging is enabled
- Try different USB cable
- Try different USB port
- On some devices, you need to select "File Transfer" or "MTP" mode when connecting

### Installation blocked:
- Enable "Install Unknown Apps" for your file manager
- Some devices require additional permissions in Developer Options

### App crashes after installation:
- Make sure you grant all required permissions:
  - Camera
  - Microphone
  - Location
  - Phone
  - SMS
- Check that your device meets minimum requirements (Android 5.0+)

---

## Quick Install Script

Create a file `install.bat` in the project root:

```batch
@echo off
echo Installing SurakshaAI APK...
cd C:\Users\Dell\AppData\Local\Android\Sdk\platform-tools
adb.exe install -r "%~dp0app\build\outputs\apk\debug\app-debug.apk"
pause
```

Then just double-click `install.bat` to install!

---

## APK Location
```
D:\AppsAND_STD\AppProj\suraksha_ai\suraksha_ai\app\build\outputs\apk\debug\app-debug.apk
```

Size: ~20.92 MB

