# Law Loader 2

An Android app-isolation sandbox with a redesigned interface. Built on the
BlackBox virtualisation engine (a VirtualApp fork), with a new Compose UI layer
that replaces the original drawer-and-grid screens.

## What this is

Law Loader runs a second copy of an installed app inside a private sandbox: its
own data directory, its own identifiers, its own permission answers. The engine
does the isolation; this repository is the app around it.

## Screens

| Screen | Purpose |
|---|---|
| Home | Runtime status, quick actions, storage, recent clones |
| Library | Search and filter host packages, clone or open, import APK/APKS/XAPK |
| App detail | Overview / Permissions / Data tabs, profile assignment, danger zone |
| Runtime | Process monitor with start/stop per clone |
| Profiles | Reusable isolation rule-sets assigned to clones |
| Automation | Trigger → action rules, persisted across restarts |
| Logs | Level-filtered runtime log with a bounded in-memory buffer |
| Diagnostics | Health score plus a pass/warn/fail checklist read from real state |
| Settings | Runtime, privacy, appearance, storage, Google services, about |

## Design

White surfaces on a lavender-tinted background, purple-blue `#5B4BE0` as the
single accent, `#3B2FB0` for depth. Status colours are kept separate from the
brand: teal healthy, amber warning, red failure. Light and dark palettes are
both defined in `ui/Theme.kt`.

## Architecture

```
app/                     Compose UI, ViewModel, repository, preferences
  data/Repository.kt     the only place that calls the engine
  data/Prefs.kt          single settings store
  data/AppLog.kt         bounded log ring buffer
  ui/MainViewModel.kt    state holder, all engine calls off the main thread
  ui/screens/            one file per screen
Bcore/                   virtualisation engine (Java + native, ndk-build)
black-reflection/        reflection helper
compiler/                annotation processor
```

The UI never touches `BlackBoxCore` directly. `Repository` is the single
boundary, which is what makes the screens testable and the engine replaceable.

## Building

Requirements: JDK 17, Android SDK 35, NDK 27.0.12077973.

```bash
./gradlew :app:assembleRelease
```

The APK lands in `app/build/outputs/apk/release/`.

### Signing

Release builds use a keystore supplied through Gradle properties:

```
LAW_STORE_FILE=/path/to/release.jks
LAW_STORE_PASSWORD=...
LAW_KEY_ALIAS=...
LAW_KEY_PASSWORD=...
```

Without them the release build falls back to the debug key so a local build
still produces an installable APK. **A debug-signed release is not distributable.**

### CI

`.github/workflows/build.yml` builds on every push to `main` and uploads the APK
as a workflow artifact. To sign in CI, add these repository secrets:

- `KEYSTORE_BASE64` — `base64 -w0 release.jks`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

## Notes on the engine

- `targetSdk` is 28. The engine depends on pre-Android-10 storage semantics;
  raising it breaks path relocation.
- ABIs: `arm64-v8a`, `armeabi-v7a`.
- The native layer is built with `ndk-build` via `Bcore/src/main/cpp/Android.mk`.

## Scope

This is a sandbox for running apps in isolation on a device you own. It is not
an anti-cheat bypass, and it does not modify other applications' network traffic
or server state.
