# RoWatch (working name)

Unofficial, fan-made Android companion app for Roblox players. Free, no ads, no paywalls — funded only by voluntary donations.

Not affiliated with, endorsed by, or sponsored by Roblox Corporation.

## Features

- **M1 — Item alerts:** watch catalog items (limiteds/UGC) and get notified on restock, price drops, and new resale lows. Data comes directly from Roblox's public API — the app has no server and collects nothing.
- **M2 — Outfit planner:** look up avatars, build outfit sets with cost totals, wishlist with price watching.

## Screenshots

<p>
  <img src="store/screenshots/01-search.png"   width="19%" alt="Catalog search">
  <img src="store/screenshots/02-item-detail.png" width="19%" alt="Item detail">
  <img src="store/screenshots/03-watchlist.png" width="19%" alt="Watchlist">
  <img src="store/screenshots/04-outfit.png"   width="19%" alt="Outfit planner">
</p>

## Status

Feature-complete for M1 (item alerts) and M2 (outfit planner). Unit tests and a signed
release build pass; the store listing is prepared but the app is **not published to Google
Play**.

## Tech

Kotlin + Jetpack Compose, Material 3. Single module, package-by-feature. Room, WorkManager, Retrofit + kotlinx.serialization, Hilt, Coil.

Languages: English, Spanish, Portuguese, German, Arabic (RTL).

## Build

Requires Android Studio (bundled JDK 21) and Android SDK 36. From CLI:

```powershell
$env:JAVA_HOME = "Z:\Android\Android studio\jbr"
.\gradlew.bat assembleDebug
```

`local.properties` must point `sdk.dir` at the Android SDK.
