# ClearNotes (v1.9.0)

An **ad-free, offline-first** Android note-taking & PDF annotation app built with Kotlin, Jetpack Compose & Material 3.

## Features
- **Notebooks & Folders:** Organize notes with custom cover colors and paper templates (Blank, Lined, Grid, Dotted, Cornell).
- **Smooth Ink & Beautification:** Pen, Highlighter, Eraser, calligraphic stroke smoothing, and shape snapping (Chaikin corner-cutting).
- **PDF Import & Annotation:** Import multi-page PDFs — each page becomes an editable note page with PDF background preserved.
- **PDF Export:** Export entire notebooks as PDF or individual pages as PNG.
- **Non-Destructive Layers:** Canva-style layer stack (add, reorder, hide, lock, rename, delete) keeping the base PDF/paper untouched.
- **Lasso Select, Images & Text:** Move, resize, and rotate handwritten strokes, text boxes, and embedded images.
- **Full-Text Search (PDF):** Extract and copy words/sentences from any PDF page.
- **Backup & Restore:** Full ZIP-based backup/restore via Android Storage Access Framework.
- **Bot Integration:** Built-in scraper profiles (BotManager) — save scraped content directly as notebooks.
- **Offline-First, Zero-Telemetry:** Room database, no network required, no analytics.

## Architecture
- **Room + KSP** — Reactive `Flow` observation from DAO → Repository `MutableStateFlow` → Compose `collectAsStateWithLifecycle()`
- **kotlinx.serialization** — Type-safe JSON converters for all complex types (strokes, layers, text, images)
- **Coroutines + Flow** — All DB/IO off main thread
- **Manual DI** — Lazy-initialized singletons in `MainActivity` (no Hilt)
- **Gradle Version Catalogs** — Centralized dependency management in `gradle/libs.versions.toml`

## Requirements
- Android 8.0+ (minSdk 26)
- Compile/Target SDK 37

## Download
- Debug APK: Build with `./gradlew :app:assembleDebug`
- Release: See [Releases](https://github.com/the-Ankul/Arch/releases)

## Build
```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Everything is offline, free, and open-source!