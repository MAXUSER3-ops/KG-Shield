# KG Shield

**KG Shield** is an early Android file-scanning prototype from KG co.

## Download for Android

**[Download the latest KG Shield APK](https://github.com/MAXUSER3-ops/KG-Shield/releases/download/latest/app-debug.apk)**

If the link is not available yet, the first successful build is still running. Check [GitHub Actions](https://github.com/MAXUSER3-ops/KG-Shield/actions) or [Releases](https://github.com/MAXUSER3-ops/KG-Shield/releases).

After installing, KG Shield appears in your Android app list and can be added to your home screen like other apps. Android may ask you to confirm installation of an APK downloaded from your browser.

## What it does

- Lets the user select a folder through Android's system folder picker.
- Reads files Android makes accessible in that selected folder.
- Calculates SHA-256 hashes and compares them with the local signature list.
- Reports known signature matches, no known match, and scan errors.
- Does not delete, modify, quarantine, or execute scanned files.

## Important limitations

- It does **not** scan the entire phone.
- Android blocks access to other apps' private data and protected system areas.
- The included `app/src/main/assets/signatures.json` is currently an empty starter database. This means the app currently has no bundled threat signatures to detect.
- A “no known match” result does **not** prove a file is safe.
- This is an early prototype, not a replacement for Google Play Protect or a reputable security product.

## Wi-Fi updates

KG Shield checks its update manifest and signature database over HTTPS when the app is opened, then periodically (about every 6 hours) while Android has an unmetered network connection. You can also tap **Check for updates**. Android/WorkManager may delay background checks to save battery, and checks wait until Wi-Fi or another unmetered connection is available.

- The signature database can refresh independently without reinstalling the app. A downloaded database is validated before it replaces the stored copy.
- The update manifest is `updates.json`. When publishing a new app version, maintainers must increase both `versionCode` and `versionName` in `app/build.gradle.kts` and update the matching values and APK URL in `updates.json`.
- A newer APK is identified in the app, but Android requires the user to confirm installation. Silent self-installation is not available to an ordinary Android app.
- This repository currently builds debug APKs. Android may reject an update over an older debug APK if the signing certificate differs. A stable release-signing key and a protected GitHub Actions secret are required before seamless in-place APK upgrades can be relied on. Never commit a signing key to the repository.

## Build

Open this project in Android Studio and build the `app` debug variant, or use the GitHub Actions workflow. Successful pushes to `main` run tests, build the APK, and publish the APK as a prerelease download.

## Project

- Package: `com.kgco.kgshield`
- Minimum Android version: Android 8.0 (API 26)
- Version: 0.2.0
