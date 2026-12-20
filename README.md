# Stampbook

Stampbook is a tactile digital passport and boarding-pass collector. Scanning or importing a flight mints an ink stamp in a passport booklet and drops a collectible ticket into a ticket box. Everything runs offline: the phone parses the IATA boarding-pass barcode itself, and airport data ships inside the app.

This repository is a Kotlin Multiplatform foundation. One `:shared` Kotlin module owns parsing, storage, and stamp minting. iOS uses native SwiftUI. Android uses native Jetpack Compose.

## Architecture

```
Stampbook/
  shared/          Kotlin Multiplatform core
    commonMain     domain models, BCBP parser, airport directory, use cases
    androidMain    AndroidSqliteDriver
    iosMain        NativeSqliteDriver
    jvmMain        in-memory JDBC driver for Linux/CI tests
  androidApp/      Jetpack Compose shell
  iosApp/          SwiftUI shell + Xcode project
```

`:shared` is the only place that talks to SQLite. Both apps call `StampbookSdk`:

- `BcbpParser` reads IATA Resolution 792 barcodes, including multi-leg passes.
- `AirportDirectory` is a bundled offline list of major airports and airlines.
- `ImportBoardingPassUseCase` saves a `FlightTicket` and mints the linked arrival `PassportStamp`.
- `StampbookRepository` exposes reactive `Flow` streams over SQLDelight.

SQLDelight tables: `Passport`, `FlightTicket`, `PassportStamp`, `Trip`, plus Phase 2 tables `TripPhotoRef` and `TripNote`. Photo rows store a platform asset id, so PhotoKit / MediaStore can be added later without a schema rewrite.

The iOS framework is named `Shared` and is built with [SKIE](https://skie.touchlab.co/), so Swift can call Kotlin `Flow` as `AsyncSequence` and `suspend` functions with `async`/`await`.

Phase 1 UI is two tabs, **Passport** and **Tickets**, plus a **+** button. On a wide screen the passport opens as a two-page spread.

## Requirements

| Tool | Version used here |
|---|---|
| JDK | 17 or 21 |
| Gradle Wrapper | 9.8.1 |
| Kotlin | 2.5.0 |
| SKIE | 0.10.17 |
| Android Studio | a release that supports AGP 9.4 |
| Xcode | 16 or newer, on a Mac |
| Android SDK | compile SDK 37.2, min SDK 26 |

Kotlin is pinned to 2.5.0 because SKIE 0.10.17 is the release that supports it. Do not bump Kotlin without checking the SKIE changelog.

## Run the shared tests

From the repository root:

```bash
./gradlew :shared:jvmTest
```

That command runs on Linux, macOS, or Windows. It covers:

- `BcbpParser` on the IATA sample, starter routes, multi-leg payloads, and malformed input
- `AirportDirectory` lookups
- `StampMintService` page/slot allocation and deterministic tilt
- SQLDelight repository CRUD, reactive queries, and sample import

iOS unit tests need a Mac. Android host tests are left off; the JVM target is the shared test runner.

## Open the Android app

1. Install Android Studio and the Android SDK (platform 37.2).
2. Open the repository root in Android Studio, not only the `androidApp` folder.
3. Let Gradle sync.
4. Run the `androidApp` configuration on an emulator or device.

Command-line build, if the SDK is installed:

```bash
./gradlew :androidApp:assembleDebug
```

The debug APK lands in `androidApp/build/outputs/apk/debug/`.

If Gradle cannot find the SDK, create `local.properties` in the repo root:

```properties
sdk.dir=/path/to/Android/Sdk
```

On the Passport tab, a phone shows one page at a time. A foldable or tablet wider than 600 dp shows a two-page spread. Tap **+** and choose a sample route such as `SIN → NRT` to collect a pass without a camera.

## Open the iOS app

iOS builds need a Mac with Xcode. This Linux environment cannot compile the SwiftUI app or the Kotlin/Native framework.

1. Install a JDK and make sure `java -version` works in Terminal.
2. Open `iosApp/iosApp.xcodeproj` in Xcode.
3. Select an iPhone or iPad simulator.
4. Press Run.

The Xcode target has a **Compile Kotlin Framework** script that runs:

```bash
./gradlew :shared:embedAndSignAppleFrameworkForXcode
```

The first build is slow because it compiles the shared Kotlin/Native framework. After that, SwiftUI talks to `Shared`.

On the simulator, tap **+** and import one of the sample passes (`SIN → NRT`, `SIN → ZRH`, `SIN → CDG`, `SIN → DPS`). Live scanning uses VisionKit `DataScannerViewController` and only appears when the device supports it.

If Xcode asks for a signing team, set your team in the target’s Signing & Capabilities pane, or put your Team ID in `iosApp/Configuration/Config.xcconfig`.

## Sample boarding-pass barcodes

These strings are valid single-leg BCBP payloads. The parser turns the Julian day into a calendar date using the current date, so the samples stay usable from year to year.

| Route | Sample id |
|---|---|
| SIN → NRT | `sin-nrt` |
| SIN → ZRH | `sin-zrh` |
| SIN → CDG | `sin-cdg` |
| SIN → DPS | `sin-dps` |

The classic IATA parser fixture is also included:

```text
M1DESMARAIS/LUC       EABC123 YULFRAAC 0834 326J001A0025 100
```

That barcode is YUL → FRA, Air Canada 0834, Julian day 326, cabin J, seat 001A.

## Verification on this scaffold

Checked on Linux with JDK 21 and the Android SDK:

- `./gradlew :shared:jvmTest` — 16 tests, all passing
- `./gradlew :shared:verifyCommonMainStampbookDatabaseMigration` — schema snapshot matches
- `./gradlew :androidApp:assembleDebug` — debug APK builds

Not checked here, because they need a Mac:

- Opening `iosApp/` in Xcode
- Compiling the Kotlin/Native `Shared` framework
- Running the SwiftUI app on a simulator or device

## What this foundation already does

- Offline BCBP parsing with typed errors
- Local SQLDelight storage
- Automatic arrival stamp on the next free slot, 4 stamps per page, tilt between -7° and +7°
- Duplicate flight detection on flight number, date, and route
- Native two-tab shells for iOS and Android

## What is intentionally later

Live flight status, accounts, cloud sync, photo picking, ticket notes on the flip side, departure stamps, and a camera scanner on Android are outside this first scaffold. The schema already has trip, photo-ref, and note tables so those screens can land without rewriting storage.

## New to Kotlin Multiplatform?

- Edit shared logic under `shared/src/commonMain`.
- Android UI lives in `androidApp/`.
- iOS UI lives in `iosApp/iosApp/`.
- After changing shared Kotlin, rebuild the app. Xcode’s run script rebuilds the iOS framework for you.
- `./gradlew :shared:jvmTest` is the fastest check that the core still works.
