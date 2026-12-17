# Air Plat — Dashboard build

Native Android application written in Java. The dashboard and local modules use SQLite on-device. No backend or network connection is required for the implemented local features.

## Implemented in this build
- Home dashboard with live SQLite counts for tasks, notes and calendar events.
- Tasks: create, mark complete/incomplete by tapping, and delete.
- Notes: create, view, and delete.
- Calendar: create and delete simple dated events. This is an in-app event list; system calendar sync and reminders are not implemented.
- Finance: record income/expenses, show totals/balance, and delete transactions. Amounts are unit-neutral; choose your own currency consistently.
- Habits: create and delete habit names. Daily completion tracking is not implemented yet.
- Settings/about information screen.
- Persian-first interface and local-only storage.

## Build APK with GitHub Actions
1. Extract this ZIP. Upload the **contents** of the `AirPlat` folder to the root of a GitHub repository (including the hidden `.github` folder).
2. Open the repository's Actions tab.
3. Run **Build Air Plat APK** (or push to `main`).
4. Open the successful workflow run and download the `AirPlat-debug-APK` artifact.
5. Extract the artifact ZIP; install the APK on your Android device.

The workflow uses Java 17, Gradle 8.7 and Android Gradle Plugin 8.6.1. The project targets Android API 35 (Android 15) and supports Android 6.0/API 23 and newer.

## Current limitations
This is a functional first dashboard build, not a finished production release. AIR Intelligence is a placeholder and has no AI connection. Biometric authentication, full settings/language switching, reminders, habit streaks, editing existing records, cloud sync, and release signing are not implemented. The debug APK is for testing.
