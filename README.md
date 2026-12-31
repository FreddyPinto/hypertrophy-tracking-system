# Hypertrophy 12W

An Android training companion for a 12-week calisthenics and weighted-backpack hypertrophy program. Built with Kotlin and Jetpack Compose, the app combines guided workouts, double-progression tracking, body measurements, nutrition targets, and local data exports.

## Features

- Four-session weekly split: Upper A, Lower A, Upper B, and Lower B
- 12-week periodization with base, progression, intensification, deload, and evaluation phases
- Guided live workouts with warm-ups, rest timers, set logging, and session summaries
- Double-progression recommendations based on completed repetitions
- Historical training log with adherence and weekly observations
- Exercise volume and backpack-load analytics
- Body-weight and circumference measurement charts
- Calculated protein, hydration, calorie-surplus, sleep, and meal-distribution guidance
- Equipment checklist, dark theme, and dynamic color support
- JSON and CSV export of workout and body-measurement data
- Local Room database storage with no required account

## Screens

| Screen | Description |
| --- | --- |
| Today | View the current week, scheduled sessions, phase targets, and progression status |
| Training Log | Track session adherence and edit exercise sets, loads, RIR, rest time, and notes |
| Guide | Review periodization rules, exercise analytics, equipment, and nutrition guidance |
| Profile | Manage body measurements, appearance preferences, and data exports |
| Active Workout | Follow a warm-up and each exercise with timers and rep logging |

## Tech Stack

- Kotlin 2.4
- Jetpack Compose with Material 3
- Android Gradle Plugin 9.1
- Room for local persistence
- Kotlin Coroutines and Flows
- Navigation Compose
- Lifecycle and ViewModel
- Gradle Version Catalog
- JUnit and Robolectric

## Requirements

- Android Studio with Android SDK 37
- JDK 17 or newer
- An Android device or emulator running API 24 or newer

## Getting Started

Clone the repository and open the project in Android Studio:

```bash
git clone https://github.com/FreddyPinto/hypertrophy-tracking-system.git
cd hypertrophy-tracking-system
```

Open the project in Android Studio, allow Gradle to sync, and run the `app` configuration on an emulator or connected Android device.

You can also build and install from the command line:

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Tests

Run the JVM unit test suite:

```bash
./gradlew testDebugUnitTest
```

## Configuration

The app uses a local Room database and does not require an API key for its core features.

An optional `.env` file can hold `GEMINI_API_KEY` if Gemini integration is added. Copy the example file and keep secrets out of source control:

```bash
cp .env.example .env
```

Update `app/build.gradle.kts` signing configuration only when preparing a real release. The repository includes AI Studio-compatible debug and release signing placeholders and should not be used to distribute a private keystore or credentials.

## Data and Privacy

Training logs, profile preferences, equipment state, and body measurements are stored locally in the app's Room database. JSON and CSV exports are generated on demand and shared through Android's standard share menu.

## Project Structure

```text
app/src/main/java/com/example/
├── data/
│   ├── local/          # Room entities, DAOs, and database
│   ├── repository/     # Application data and export operations
│   └── seed/           # Initial program and 12-week data
├── domain/model/       # Periodization, nutrition, and shared models
└── ui/
    ├── dashboard/      # Today screen
    ├── guide/          # Guide and analytics
    ├── log/            # Training log
    ├── profile/        # Measurements, preferences, and exports
    ├── workout/        # Active workout flow
    └── theme/          # Compose theme and typography
```

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for the full license text.
