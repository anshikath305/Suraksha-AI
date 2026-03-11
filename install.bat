@echo off
echo ========================================
echo   Installing SurakshaAI APK
echo ========================================
echo.

set ADB_PATH=C:\Users\Dell\AppData\Local\Android\Sdk\platform-tools\adb.exe
set APK_PATH=%~dp0app\build\outputs\apk\debug\app-debug.apk

echo Checking if device is connected...
"%ADB_PATH%" devices
echo.

if not exist "%APK_PATH%" (
    echo ERROR: APK not found at %APK_PATH%
    echo Please build the project first: gradlew.bat assembleDebug
    pause
    exit /b 1
)

echo Installing APK...
"%ADB_PATH%" install -r "%APK_PATH%"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo   Installation Successful!
    echo ========================================
    echo The app has been installed on your device.
) else (
    echo.
    echo ========================================
    echo   Installation Failed
    echo ========================================
    echo Make sure:
    echo 1. Your device is connected via USB
    echo 2. USB Debugging is enabled
    echo 3. You accepted the USB debugging prompt on your device
)

echo.
pause

