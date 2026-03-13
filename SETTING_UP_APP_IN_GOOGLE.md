# Setting Up NutriTrack in Google Cloud Console

This guide walks through configuring Google Cloud so the NutriTrack app can sign in with Google and access Google Sheets.

## Prerequisites

- A Google account
- The app installed on an emulator or device
- Access to [Google Cloud Console](https://console.cloud.google.com)

## 1. Get Your App's SHA-1 Signing Certificate

The SHA-1 fingerprint identifies your app to Google. For **debug builds**, run:

```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android
```

Look for the `SHA1:` line in the output. Example:

```
SHA1: F8:88:BC:58:5B:EF:1C:90:10:CB:1B:41:34:59:63:DB:BB:80:F0:B8
```

For **release builds**, use your release keystore instead:

```bash
keytool -list -v -keystore /path/to/your/release.keystore -alias your_alias
```

## 2. Create a Google Cloud Project

1. Go to [console.cloud.google.com](https://console.cloud.google.com)
2. Click the project dropdown at the top of the page
3. Click **New Project**
4. Enter a project name (e.g., "NutriTrack")
5. Click **Create**
6. Make sure the new project is selected in the project dropdown

## 3. Enable the Google Sheets API

1. Navigate to **APIs & Services > Library**
2. Search for **Google Sheets API**
3. Click on it and click **Enable**

## 4. Configure the OAuth Consent Screen

1. Navigate to **APIs & Services > OAuth consent screen**
2. Select **External** user type and click **Create**
3. Fill in the required fields:
   - **App name**: NutriTrack
   - **User support email**: your email address
   - **Developer contact information**: your email address
4. Click **Save and Continue**
5. Navigate to **Data Access** in the left menu, then click **Add or Remove Scopes**
   - Add `https://www.googleapis.com/auth/spreadsheets`
   - Click **Update**, then **Save and Continue**
6. On the **Test users** page, click **Add Users**
   - Add the Google account email you will use to sign in on the emulator/device
   - Click **Save and Continue**
7. Review and click **Back to Dashboard**

**Note**: While the consent screen is in "Testing" mode, only the test users you add can sign in. You must add your Google account here.

## 5. Create an OAuth Client ID (Android)

1. Navigate to **APIs & Services > Credentials**
2. Click **Create Credentials > OAuth client ID**
3. Select **Application type**: **Android**
4. Fill in:
   - **Name**: NutriTrack Android (debug)
   - **Package name**: `com.nutritrack.app`
   - **SHA-1 certificate fingerprint**: paste the SHA-1 from Step 1
5. Click **Create**

No client ID needs to be added to the app code. Google Play Services on the device matches the credential automatically using the package name and SHA-1.

## 6. Test the Sign-In

1. Rebuild and install the app:

   ```bash
   JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home ./gradlew installDebug
   ```

2. Launch the app on the emulator
3. Tap **Sign In with Google**
4. Select the Google account you added as a test user
5. Grant the Sheets API permission when prompted

## Troubleshooting

### Error Code 10 (DEVELOPER_ERROR)

This means Google can't match your app to an OAuth credential. Verify:

- The **package name** in the OAuth client ID matches `com.nutritrack.app`
- The **SHA-1 fingerprint** matches your signing keystore (debug vs release)
- The Google Sheets API is **enabled** in the project
- You are using the correct Google Cloud project

### Error Code 16 (CANCELED)

The user cancelled the sign-in flow. No action needed.

### Error Code 4 (SIGN_IN_REQUIRED)

The user needs to sign in again. This can happen after token expiry.

### Sign-in Succeeds but Sheets Access Fails

- Ensure the `https://www.googleapis.com/auth/spreadsheets` scope is added to the OAuth consent screen
- Ensure the user granted the Sheets permission during sign-in
- Check that a spreadsheet ID is configured in the app's Settings screen
