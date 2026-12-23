# FrameCraft

Offline-first Android app for **PVC/uPVC & Aluminum Window and Door Design**, automatic cost & material takeoff calculation, and native vector PDF quotation/contract export — similar in workflow to DoorWin.

## Tech Stack
- **Kotlin** `2.5.0` (AGP `9.5.3` built-in Kotlin)
- **Gradle** `9.6.1` (`compileSdk 37.1`, `targetSdk 36`, `minSdk 26`, JDK 21)
- **UI**: Jetpack Compose BOM `2026.12.00`, Material 3 `1.5.0`, Navigation Compose `2.10.2`
- **Database**: Room `2.8.5` with KSP `2.3.16`
- **Serialization & Async**: `kotlinx-serialization-json 1.13.0`, Coroutines `1.11.0`

## Features
- **Interactive CAD Designer**: Rectangular, Round Arch, Segmental Arch, and Trapezoid frames; 1–4 × 1–3 configurable bays; tap-to-edit pane openings with European swing dashed indicators and sliding arrows; RAL/anodized/woodgrain finishes; glazing options; fly screens, roller shutters, sills, and trickle vents.
- **Cost & Material Takeoff Engine**: Profile, mullion, sash, and bead lengths, `6m` stock bar counts with waste %, glass area & weight, hardware sets, labor, profit margin, discounts, and VAT.
- **Projects, Customers & PDF Quotes/Contracts**: Local Room CRM, one-tap Quotation ↔ Contract conversion, and multi-page A4 vector PDF export with embedded window drawings.
- **Catalog & Settings**: Editable base rates, currency switcher (`USD`, `ETB`, `EUR`, `GBP`, `TRY`, `AED`), measurement units (`mm`, `cm`, `in`), default terms, and JSON backup export.

## Build & Test
```bash
./gradlew testDebugUnitTest assembleDebug
```
