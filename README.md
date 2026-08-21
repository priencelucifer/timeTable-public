# HourSpeed clients

HourSpeed makes the time you invest in learning, fitness, work, and personal
goals visible. This public repository contains the React website client, native
Android client, and shareable Google Play listing assets.

## Features

- Email and Google sign-in
- Activity creation, editing, recoverable deletion, and restoration
- Start, pause, resume, and stop timers
- Manual time entries with scroll-wheel duration selection
- 30-minute reminders while a timer remains active
- Daily, weekly, monthly, and lifetime analytics
- Responsive web interface
- Native Android interface built with Jetpack Compose
- Light and dark appearance
- In-app account deletion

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
HOURSPEED_API_BASE_URL=https://your-api.example.com/api/v1
HOURSPEED_GOOGLE_WEB_CLIENT_ID=your-google-web-client-id.apps.googleusercontent.com
```

Then run:

```powershell
Set-Location mobile
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Google sign-in also requires an Android OAuth registration for package
`top.rickykashyap.hourspeed` that matches your signing certificate.

## Play Store assets

The `play-assets` folder contains the listing copy, icon, feature graphic, and
three phone screenshots used for the HourSpeed closed test. It does not contain
an app bundle, signing key, OAuth credential, or deployment configuration.
