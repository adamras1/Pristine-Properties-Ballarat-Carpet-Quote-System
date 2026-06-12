# Pristine Properties Ballarat — Android App

Carpet Cleaning Quote Calculator for Android, built with Jetpack Compose.

---

## Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 11+
- Android device or emulator running API 26+

---

## Setup Steps

### 1. Open in Android Studio

Open Android Studio → **File → Open** → select the `android/` folder inside this project.

Android Studio will sync Gradle automatically. Wait for it to finish (first sync downloads dependencies and may take 2–3 minutes).

### 2. Trust the Project

If prompted "Trust and open project?", click **Trust Project**.

### 3. Build the App

Click **Build → Make Project** (or press `Ctrl+F9` / `Cmd+F9`).

### 4. Run on a Device

**Physical device:**
- Enable Developer Options on your Android phone (Settings → About → tap Build Number 7 times)
- Enable USB Debugging
- Connect via USB and select your device in Android Studio's device picker

**Emulator:**
- Open **Device Manager** in Android Studio
- Create a new Virtual Device (Pixel 6 / API 34 recommended)
- Click the green Run button

### 5. Install

Press the green **Run** button (▶) or press `Shift+F10` to build and install.

---

## Project Structure

```
android/
├── app/
│   ├── build.gradle.kts              # App dependencies & config
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/pristineproperties/quotecalculator/
│           ├── MainActivity.kt       # Entry point, header, tabs, routing
│           ├── data/
│           │   ├── Models.kt         # Data classes & pricing constants
│           │   ├── SupabaseClient.kt # Supabase singleton
│           │   ├── SettingsRepository.kt  # DB read/write
│           │   └── QuoteViewModel.kt # All app state & business logic
│           └── ui/
│               ├── theme/            # Colors, typography, Material theme
│               ├── components/       # Shared widgets (TealCheckbox)
│               └── screens/
│                   ├── RoomsScreen.kt
│                   ├── HallwayScreen.kt
│                   ├── StairsScreen.kt
│                   ├── JimsLeadScreen.kt
│                   ├── SummarySection.kt
│                   └── SettingsDialog.kt
├── gradle/
│   ├── libs.versions.toml            # Dependency version catalog
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Build a Release APK

1. **Build → Generate Signed Bundle/APK**
2. Choose **APK**
3. Create or select a keystore file
4. Fill in alias and passwords
5. Choose **release** build variant
6. Click **Finish** — the APK will be in `app/release/`

Share the APK file with any Android device to install it directly.

---

## Supabase Connection

The app connects to the same Supabase project as the web app. Credentials are embedded in `app/build.gradle.kts` as `buildConfigField` entries. If you rotate the Supabase anon key, update those two values and rebuild.
