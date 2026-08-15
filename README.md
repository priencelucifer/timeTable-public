# TimeTable clients

TimeTable helps people measure the time they invest in learning, fitness, work,
and other activities. This public repository contains the React website client
and native Android client with a shared feature set.

## Features

- Email and Google sign-in UI
- Activity creation, editing, archiving, and restoration
- Start, pause, resume, and stop timers
- Manual time entries
- Daily, weekly, monthly, and lifetime analytics
- Responsive web interface
- Native Android interface built with Jetpack Compose
- Light and dark appearance

## Repository scope

This is a client-only release. Server source, database files, deployment data,
live service addresses, authentication credentials, and signing material are
intentionally excluded. The clients require a compatible API that you provide
and configure yourself.

Do not commit real runtime configuration, OAuth credentials, signing keys, APKs,
or app bundles. The supplied examples contain placeholders only.

## Web client

Requirements: Node.js 20 or newer and pnpm.

```powershell
Set-Location web
pnpm install
Copy-Item public/config.example.js public/config.js
pnpm dev
```

Edit the untracked `web/public/config.js` file and provide your API base URL and
Google web client ID. Create a production bundle with `pnpm build`.

## Android client

Open the `mobile` folder in Android Studio, or build with JDK 17 and Android SDK
36. Put your local settings in `%USERPROFILE%\.gradle\gradle.properties`:

```properties
TIMETABLE_API_BASE_URL=https://your-api.example.com/api/v1
TIMETABLE_GOOGLE_WEB_CLIENT_ID=your-google-web-client-id.apps.googleusercontent.com
```

Then run:

```powershell
Set-Location mobile
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Google sign-in also requires an Android OAuth registration that matches your
application ID and signing certificate.
