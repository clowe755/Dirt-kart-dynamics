# DirtKart Dynamics

Offline-first Android dirt kart race-night logging MVP.

## Included
- Dashboard with kart and run counts
- Kart garage with driver/chassis profiles
- Race sessions: Practice, Qualifying, Heat, Feature, Test (any order)
- Best lap, track conditions, and setup notes
- Local-only saved history
- GitHub Actions debug APK workflow

## Build
Android Gradle Plugin 8.7.3, JDK 17, Android SDK 35.
Run `gradle :app:assembleDebug` from project root with Gradle 8.9.
Or push to GitHub and use Actions > Build Android APK > Run workflow.

## Limitations
This is an initial MVP, not a finished setup simulator. No automatic recommendations,
tire garage, QR scanning, voice coaching, cloud sync, or PDF export yet.
Data is stored locally in SharedPreferences; uninstalling may erase it.
The GitHub Actions workflow has not been run or verified in this environment.
The APK is a debug build for testing, not a Play Store release.
