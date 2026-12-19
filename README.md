# Fitness Ledger

**An offline-first Android fitness journal built with Kotlin and Jetpack Compose.**

Fitness Ledger is an Android MVP for recording daily nutrition totals, hydration and body weight, with optional read-only step import from Android Health Connect.

## Current functionality

- Daily calorie, protein and water totals with local persistence.
- Latest body-weight check-in with basic input validation.
- Optional step-count import through Health Connect; access is read-only and user-controlled.
- Dark Material 3 interface designed for phone screens.
- No account, backend, analytics, advertising or cloud sync.

## Not included yet

This release does not contain a food catalogue, barcode scanner, meal history, weight trend charts, GPS run tracking, Strava integration or coaching. Those require separate implementation and testing; they are not advertised as working features.

## Build

Requirements: JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions runs the same build and unit-test tasks on pushes and pull requests. Download the APK from the workflow's **Artifacts** section.

## Health Connect

On a supported Android device, install or update Health Connect. In the app, select **Connect / refresh steps** and grant step-read access. If Health Connect is unavailable or permission is declined, the manual logging features remain usable.

## Privacy

All manually entered values are stored in this app's private SharedPreferences on the device. There is no server or account sync. See [PRIVACY.md](PRIVACY.md).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Please open an issue before large changes.

## License

MIT. See [LICENSE](LICENSE).


## Continuous integration

The Android CI workflow provisions Android SDK platform 35 and build-tools 35.0.0, builds the debug variant, runs local unit tests, and uploads the APK as a workflow artifact.
