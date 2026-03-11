# Google Maps API Key Setup Guide

## Why You Need It
The Safe Map feature requires a Google Maps API key to display the map overlay and heatmap. Without it, you'll see a message instead of the map.

## How to Get Your Google Maps API Key

### Step 1: Create a Google Cloud Project
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Sign in with your Google account
3. Click "Select a project" → "New Project"
4. Enter project name: "SurakshaAI" (or any name)
5. Click "Create"

### Step 2: Enable Maps SDK for Android
1. In the Google Cloud Console, go to **APIs & Services** → **Library**
2. Search for "Maps SDK for Android"
3. Click on it and click **Enable**

### Step 3: Create API Key
1. Go to **APIs & Services** → **Credentials**
2. Click **+ CREATE CREDENTIALS** → **API Key**
3. Copy the API key that appears
4. (Optional but recommended) Click **Restrict key**:
   - Under "Application restrictions", select "Android apps"
   - Click "Add an item"
   - Enter your app's package name: `com.surakshaai`
   - Get your SHA-1 certificate fingerprint (see below)
   - Enter it in the "SHA-1 certificate fingerprint" field
   - Under "API restrictions", select "Restrict key"
   - Check "Maps SDK for Android"
   - Click "Save"

### Step 4: Get SHA-1 Certificate Fingerprint (for Debug)
Run this command in your project directory:
```bash
cd suraksha_ai
keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

Look for the "SHA1" value and copy it.

### Step 5: Add API Key to Your App
1. Open `app/src/main/AndroidManifest.xml`
2. Find this line (around line 70):
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_GOOGLE_MAPS_API_KEY" />
   ```
3. Replace `YOUR_GOOGLE_MAPS_API_KEY` with your actual API key:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="AIzaSyYourActualAPIKeyHere" />
   ```
4. Save the file
5. Rebuild the app: `.\gradlew.bat assembleDebug`

## Free Tier Limits
- Google Maps Platform offers $200 free credit per month
- This is typically enough for thousands of map loads
- No credit card required for basic usage

## Troubleshooting
- **Map still not showing**: Make sure the API key is correct
- **"This app won't run without Google Play services"**: Install Google Play Services on your device
- **API key errors**: Check that Maps SDK for Android is enabled in Google Cloud Console

