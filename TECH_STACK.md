# Tech Stack

Based on the repository's configuration and documentation, this project is a native Android application named **NutriTrack**. Here is the overall tech stack:

## 📱 Core Application
*   **Platform**: Android (Min SDK 26, Target SDK 34)
*   **Language**: Java 11 (for Android source), Java 17 (for build tooling via `jenv`)
*   **Build System**: Gradle
*   **Architecture**: Repository pattern where each data source has a repository class wired directly to Activities (it notably does *not* use ViewModel/MVVM).

## 🎨 User Interface
*   **UI Framework**: Standard Android XML Views (ConstraintLayout, RecyclerView)
*   **Design System**: Material Design Components
*   **Charting**: [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart) for data and progress visualization.

## 💾 Data & Storage
*   **Local Database**: Raw SQLite using `SQLiteOpenHelper` (no ORM like Room), utilizing a custom Flyway-style migration runner.
*   **Remote Database**: The app uses the **Google Sheets API v4** as its remote backend storage mechanism.
*   **Serialization**: Gson for JSON parsing and local caching.
*   **Settings State**: `SharedPreferences` (backed up automatically via Android Backup).

## ☁️ Cloud & Networking
*   **Authentication**: Google Play Services Auth (Google Sign-In / OAuth2) via `GoogleAccountCredential`.
*   **Networking**: Google API Client for Android using `NetHttpTransport`.
*   **Event Driven**: Google Cloud Pub/Sub REST API (used for receiving remote Google Sheet change notifications).

## 🧠 Machine Learning
*   **On-Device ML**: Google ML Kit Text Recognition (bundled on-device model) used for parsing text, likely from nutrition labels.

## 🧪 Testing & Quality
*   **Unit Testing**: JUnit 4, Mockito 5, Robolectric, and ArchUnit.
*   **UI / Instrumented Testing**: Espresso 3.7 and `ActivityScenario`.
*   **Coverage**: JaCoCo (with a configured coverage gate of 70% for non-UI code).
*   **CI/CD**: Configured using Harness (via `harness.yaml`).
