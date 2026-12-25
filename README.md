# KG Shield (Android prototype)

KG Shield is an educational Android file-scanning prototype by KG co.

## What it does
- Asks the user to choose a folder with Android's system folder picker.
- Requests persistent read access only to that selected folder.
- Recursively reads accessible files and calculates SHA-256 hashes.
- Compares hashes against a locally maintained JSON signature list.
- Reports **Known threat**, **No known match**, or **Scan error**.

## Important limitations
This is **not a complete antivirus** and does not scan the whole phone. Android does not allow ordinary apps to inspect other apps' private data or protected system areas. The app scans only the folder the user selects and files the provider makes readable.

The included `signatures.json` is intentionally empty. Until a trustworthy, maintained signature source is added and validated, the scanner has no known malware hashes to match. **No known match does not mean a file is safe.** Hash matching also cannot detect unknown or modified malware.

The prototype does not delete, quarantine, modify, or execute scanned files.

## Build
Open this project in Android Studio (a recent version with Android Gradle Plugin 8.7.3 support), allow Gradle sync, then run the `app` configuration on an Android device or emulator.

## Tests
Run the unit tests with:
```bash
./gradlew test
```
The GitHub Actions workflow runs the same unit-test task. A successful CI run is required before treating the project as build-verified.

## Signature format
`app/src/main/assets/signatures.json` is a JSON object mapping lowercase SHA-256 hex digests to descriptive labels:
```json
{
  "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa": "Example label"
}
```
Only add hashes from a reputable source with clear provenance and licensing. Never treat an unverified list as authoritative.
