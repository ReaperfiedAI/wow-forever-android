# wow-forever-android

Android app scaffold for browsing **WoW: Forever** talent data. Talents are defined in a CSV
fetched at runtime and rendered in a RecyclerView.

## Data flow

1. `TalentsFetcher` downloads the talents CSV over the network
   (default source: `data/talents-sample.csv` from this repo via raw.githubusercontent.com).
2. `TalentData.parseTalentsCsv` parses the CSV into a typed data model (`data class Talent`).
3. `MainActivity` renders the parsed talents in an Android RecyclerView, one row per talent.

## Layout

```
wow-forever-android/
├── settings.gradle               # repositories + module list
├── build.gradle                  # plugin versions (AGP + Kotlin)
├── gradle.properties
├── app/
│   ├── build.gradle              # :app module — com.android.application + kotlin-android
│   └── src/main/kotlin/com/reaperfiedai/wowforever/   (manifest in src/main, tests in src/test)
│       ├── TalentData.kt         # data model + CSV parser
│       ├── TalentsFetcher.kt     # network fetch of the talents CSV
│       └── MainActivity.kt       # RecyclerView UI (adapter + entry point)
└── data/
    └── talents-sample.csv        # sample talent table, fetched at runtime
```

## CSV schema

| column      | meaning                                                        |
|-------------|-----------------------------------------------------------------|
| `id`        | stable identifier                                              |
| `name`      | display name                                                   |
| `tier`      | integer tier (1 = top)                                         |
| `requires`  | pipe-separated prerequisite talent ids (`a\|b`), may be empty  |
| `description` | free text; quoted fields with `""` escapes are supported     |

Header order is resolved by name, so columns may be reordered without code changes.

## Building

Needs JDK 17 or newer and the Android SDK (platform 35). Open the folder in Android Studio, or
set `sdk.dir` in `local.properties` (or `ANDROID_HOME`) and run:

```
./gradlew :app:assembleDebug     # APK in app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest # CSV parser tests
```

Plugin versions are pinned in the root `build.gradle`.

### VPN Portal App builder

Pick `wow-forever-android` and tap **Build & install**. The default APK path is correct. The versions
match VpnPortal (AGP 8.7.3, Gradle 8.11.1, Kotlin 2.0.21, SDK 35). Don't edit files in the build
server's copy: App builder updates it with `git pull --ff-only`, which stops on conflicting changes.
