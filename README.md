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
├── build.gradle                  # root Gradle config (AGP + kotlin-android plugin)
├── gradle.properties
├── app/
│   ├── build.gradle              # :app module — com.android.application + kotlin-android
│   └── src/main/kotlin/com/reaperfiedai/wowforever/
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

The project uses the classic Kotlin/Android toolchain (`kotlin-android` plugin + kotlinc-style
`android.*` stdlib bindings). Open in Android Studio / point Gradle at your Android SDK to build:

```
gradle :app:build
```

Plugin versions are pinned in the root `build.gradle` (as in the kotlinc-android standalone
reference project); bump them if your local toolchain differs. Note: this scaffold has not been
compiled in CI yet — first build is untested against a real Android SDK.
