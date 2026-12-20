# Fitness Ledger

A small Android journal for the numbers you actually track: calories, protein, water, weight and steps. It works offline, has no account, and keeps every entry in the app's private storage.

## What it does

- **Today** — log calories, protein and water; add water in 250 ml increments; record a weight check-in.
- **History** — review the last seven days, see a simple calorie chart and streak, and reopen any day to edit it.
- **Steps** — optionally import the current day's step count from Health Connect with read-only permission.
- **Clear day** — remove a day's entry if you logged it by mistake.

Data stays on the device. There is no sign-in, server, analytics, advertising or sync.

## What it does not do

No barcode scanning, food database, GPS tracking, social features, or cloud backup. Those are separate pieces of work and are not implied by this release.

## Build and test

Requirements: JDK 17, Android SDK platform 36 with build-tools 36.0.0, Gradle 8.11.1.

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

CI runs the same two tasks on every push to `main` and on pull requests. The debug APK is uploaded as a workflow artifact.

## How it is put together

| Area | Responsibility |
| --- | --- |
| `data/` | Entry models, key/value storage contract and repository |
| `domain/` | Input validation, summaries and streak calculation (pure Kotlin) |
| `health/` | Health Connect step access |
| `ui/` | Compose screens and theme |
| `LedgerViewModel.kt` | Screen state and edits |

Entries are keyed by ISO date (`YYYY-MM-DD`), so a past day can be opened again. The storage contract keeps the repository testable without an Android device.

## Health Connect

Install or update Health Connect, then tap **Import steps** and grant read access to step records. If Health Connect is unavailable or permission is declined, the rest of the app works normally. Permission can be revoked in Android settings at any time.

## Privacy

See [PRIVACY.md](PRIVACY.md). Backups are disabled so entries are not copied to cloud storage.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

MIT. See [LICENSE](LICENSE).
