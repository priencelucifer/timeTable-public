# Google Play assets

Generate the HourSpeed listing assets with Node.js and `sharp`:

```powershell
Set-Location play-assets
npm install --no-save --package-lock=false sharp
node .\generate-assets.mjs
```

Generated files:

- `hourspeed-icon-512.png`: 512 x 512 Play Store icon
- `hourspeed-feature-graphic-1024x500.png`: 1024 x 500 feature graphic
- `hourspeed-phone-today-1080x1920.png`: Today/timer screenshot
- `hourspeed-phone-insights-1080x1920.png`: insights screenshot
- `hourspeed-phone-activities-1080x1920.png`: activity-management screenshot

The screenshots reproduce the layouts and features implemented by the Android
Compose client using representative sample data.
