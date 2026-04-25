# CropManager — Agricultural Crop Management

An Android application developed in **Kotlin** for monitoring and managing agricultural crops. It allows users to register crops with their ideal temperature and humidity conditions, and sends real-time alerts based on the device's built-in sensors.

---

## Features

- **Language selection** on the start screen (English / French)
- **Crop listing** with summarized information for each entry
- **Create and edit** crops using a complete form
- **Delete** crops via long press with confirmation dialog
- **Sensor readings** for ambient temperature and relative humidity in real time
- **Push notifications** when temperature or humidity exceed the thresholds defined for a crop
- **Reverse geolocation** — converts GPS coordinates into a human-readable address via Geocoder
- **Dual persistence**: local SQLite database + synchronization with Firebase Realtime Database

---

## Project Architecture

```
app/
└── src/main/java/com/example/projetfinal/
    ├── Crop.kt                  # Data class — crop model
    ├── CropType.kt              # Enum — crop types (Cereal, Vegetable, Fruit)
    ├── CropDatabaseHelper.kt    # SQLiteOpenHelper — local database creation/migration
    ├── CropDAO.kt               # DAO — CRUD operations (SQLite + Firebase)
    ├── CropAdapter.kt           # Adapter for the crop ListView
    ├── MainActivity.kt          # Start screen — language selection
    ├── CropListActivity.kt      # Main screen — crop list + sensor readings
    ├── ManageCropActivity.kt    # Create/edit crop screen
    └── NotificationHelper.kt   # Helper — notification creation and delivery
```

---

## Technologies Used

| Technology | Purpose |
|---|---|
| **Kotlin** | Primary language |
| **Android SDK 35** | Target platform |
| **Android SDK 31** | Minimum SDK (Android 12) |
| **SQLite** | Local storage for crops |
| **Firebase Realtime Database** | Cloud data synchronization |
| **Android SensorManager** | Device temperature and humidity readings |
| **Geocoder (Android)** | Reverse geocoding (coordinates → address) |
| **NotificationCompat** | Push alert notifications |
| **Material Components** | UI components (FAB, AlertDialog, etc.) |

---

## Screen Flow

```
MainActivity (Language selection)
        │
        ▼
CropListActivity (Crop list + sensor readings)
        │
        ├── [Tap] ──► ManageCropActivity (Edit crop)
        ├── [Long press] ──► AlertDialog (Confirm deletion)
        └── [FAB +] ──► ManageCropActivity (New crop)
```

---

## Data Model — `Crop`

| Field | Type | Description |
|---|---|---|
| `id` | `Int` | Unique identifier (auto-increment) |
| `name` | `String` | Crop name |
| `type` | `CropType` | Type: `CEREAL`, `VEGETABLE`, or `FRUIT` |
| `minTemperature` | `Double` | Minimum recommended temperature (°C) |
| `maxTemperature` | `Double` | Maximum tolerated temperature (°C) |
| `minHumidity` | `Double` | Minimum recommended humidity (%) |
| `maxHumidity` | `Double` | Maximum tolerated humidity (%) |
| `latitude` | `Double` | Latitude of the crop location |
| `longitude` | `Double` | Longitude of the crop location |
| `plantingDate` | `String` | Planting date (format `dd/MM/yyyy`) |
| `address` | `String` | Human-readable address (retrieved via Geocoder) |
| `comments` | `String` | Additional notes (optional) |

---

## Alert System

The application continuously monitors the device sensors and sends notifications when:

- The **temperature** exceeds the maximum or falls below the minimum threshold of any registered crop
- The **humidity** exceeds the maximum or falls below the minimum threshold of any registered crop

Notifications are displayed in the Android notification panel with high priority, identifying the crop name and the violated limit value.

> **Note:** On devices or emulators that do not have physical `TYPE_AMBIENT_TEMPERATURE` or `TYPE_RELATIVE_HUMIDITY` sensors, the corresponding fields will display an unavailability message.

---

## Firebase Synchronization

Every **insert**, **update**, or **delete** operation on the local SQLite database is automatically mirrored in the **Firebase Realtime Database** under the `/crops/{id}` node. This ensures cloud persistence and the possibility of multi-device access.

---

## How to Run

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (latest version)
- JDK 11+
- A [Firebase](https://firebase.google.com/) account with a configured project
- A valid `google-services.json` file placed inside the `app/` folder

### Steps

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd ProjetFinal
   ```

2. Open the project in **Android Studio**.

3. Make sure the `app/google-services.json` file is configured with your Firebase project.

4. Sync dependencies with Gradle:
   ```
   File > Sync Project with Gradle Files
   ```

5. Run the application on an emulator or physical device (Android 12+):
   ```
   Run > Run 'app'
   ```

---

## Main Dependencies

```kotlin
// build.gradle.kts (app)
implementation(libs.androidx.core.ktx)
implementation(libs.androidx.appcompat)
implementation(libs.material)
implementation(libs.androidx.activity)
implementation(libs.androidx.constraintlayout)
implementation(libs.firebase.database)
```

---

## Permissions (AndroidManifest)

| Permission | Reason |
|---|---|
| `POST_NOTIFICATIONS` | Required to send alert notifications (mandatory on Android 13+) |

---

## Full File Structure

```
ProjetFinal/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/example/projetfinal/
│           │   ├── Crop.kt
│           │   ├── CropAdapter.kt
│           │   ├── CropDAO.kt
│           │   ├── CropDatabaseHelper.kt
│           │   ├── CropListActivity.kt
│           │   ├── CropType.kt
│           │   ├── MainActivity.kt
│           │   ├── ManageCropActivity.kt
│           │   └── NotificationHelper.kt
│           └── res/
│               └── ...
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── README.md
```

---

## Author

Final project developed for the **Developing Mobile-First Applications** course in Kotlin.
