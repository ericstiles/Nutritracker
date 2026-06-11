# Tech Stack

## NutriTrack Android App

| Layer | Technology |
|-------|-----------|
| Language | Java 11 (Android source), Java 17 (build tooling via jenv) |
| Platform | Android API 26+ |
| Build | Gradle |
| UI | Material Design Components, RecyclerView, standard Android Views |
| Local storage | SQLite via `SQLiteOpenHelper` (no ORM), with a custom Flyway-style migration runner |
| Remote storage | Google Sheets API v4 |
| Auth | Google Play Services Auth (`GoogleAccountCredential`, `GoogleSignIn`) |
| HTTP | Google API Client for Android (`NetHttpTransport`, `GsonFactory`) |
| Serialization | Gson |
| Unit testing | JUnit 4, Mockito 5 (`MockitoJUnitRunner.StrictStubs`) |
| UI testing | Espresso 3.7, `ActivityScenario` |
| Settings | `SharedPreferences` (backed up via Android Backup) |

## Architecture

Repository pattern — each data source has its own repository class (e.g., `SqliteEntryRepository`, `SheetsEntryRepository`, `SheetsWeightRepository`). Activities wire them together directly (no ViewModel/MVVM).
