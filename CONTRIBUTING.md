# Contributing

Thanks for helping improve Fitness Ledger.

1. Open an issue describing the bug or change before starting large work.
2. Keep pull requests focused and explain the user-visible result.
3. Build and test before sending a PR:
   - `gradle assembleDebug`
   - `gradle testDebugUnitTest`
4. For UI changes, include a screenshot. For device-specific bugs, include the device and Android version.
5. Never commit credentials, personal health data, signing keys or local configuration.

The validation and summary rules live in `domain/LedgerMath.kt` as pure Kotlin and have unit tests. Prefer adding a test there over duplicating rules in a screen.

Health data is sensitive. Keep Health Connect access explicit and read-only unless a change is separately reviewed.
