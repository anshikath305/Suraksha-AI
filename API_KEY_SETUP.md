# Google Maps API Key Integration Guide

## Step-by-Step Instructions

### Step 1: Get Your Google Maps API Key

1. **Go to Google Cloud Console**: https://console.cloud.google.com/
2. **Create or Select a Project**
3. **Enable Maps SDK for Android**:
   - Go to "APIs & Services" → "Library"
   - Search for "Maps SDK for Android"
   - Click "Enable"
4. **Create API Key**:
   - Go to "APIs & Services" → "Credentials"
   - Click "+ CREATE CREDENTIALS" → "API Key"
   - Copy the generated API key

### Step 2: Insert API Key in AndroidManifest.xml

**File Location**: `app/src/main/AndroidManifest.xml`

**Find this section** (around lines 67-70):
```xml
<!-- Google Maps API Key - Replace with your actual API key -->
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_GOOGLE_MAPS_API_KEY" />
```

**Replace `YOUR_GOOGLE_MAPS_API_KEY` with your actual API key**:
```xml
<!-- Google Maps API Key -->
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="AIzaSyYourActualAPIKeyHere123456789" />
```

### Step 3: Rebuild and Install

After adding the API key:
```bash
# Rebuild the app
.\gradlew.bat assembleDebug

# Install on device
.\gradlew.bat installDebug
```

## Example

**Before** (line 70):
```xml
android:value="YOUR_GOOGLE_MAPS_API_KEY"
```

**After** (with your actual key):
```xml
android:value="AIzaSyB1234567890abcdefghijklmnopqrstuvwxyz"
```

## Important Notes

- ✅ Keep your API key private - don't commit it to public repositories
- ✅ Consider restricting the API key to your app's package name
- ✅ Google provides $200 free credit per month (usually enough for testing)
- ✅ The API key should start with "AIzaSy"

## Troubleshooting

- **Map still not showing?** 
  - Make sure you enabled "Maps SDK for Android" in Google Cloud Console
  - Verify the API key is correct (no extra spaces)
  - Rebuild the app after adding the key

- **API key errors?**
  - Check that billing is enabled (even with free tier)
  - Verify the key is not restricted incorrectly

