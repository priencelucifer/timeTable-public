# HourSpeed Android client

This directory contains the native Android client built with Kotlin and Jetpack
Compose. It connects to a compatible API supplied by the developer.

## Included

- Email registration and login
- Google sign-in through Android Credential Manager, with an all-account fallback and actionable errors
- Encrypted bearer-token storage backed by Android Keystore
- Dashboard, live timer, analytics, activity management, and manual sessions
- Recoverable activity deletion and scroll-wheel duration selection
- 30-minute running-session reminders (with Android 13+ notification permission)
- Account controls, manual sync, sign-out, and light/dark appearance
- Permanent account deletion from the Account screen

## Configuration

Add your local values to `%USERPROFILE%\.gradle\gradle.properties`:

```properties
HOURSPEED_API_BASE_URL=https://your-api.example.com/api/v1
HOURSPEED_GOOGLE_WEB_CLIENT_ID=your-google-web-client-id.apps.googleusercontent.com
```

Keep real credentials and private signing material outside this repository.
Google sign-in requires an Android OAuth registration matching the app ID and
the certificate used to sign your build.

The application ID is `top.rickykashyap.hourspeed`. Release signing files stay
local and are intentionally excluded from this public repository.

## Build

Open this directory in Android Studio, or use JDK 17 and Android SDK 36:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```
