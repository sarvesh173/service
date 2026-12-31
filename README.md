# Hermes Voice Call

Open-source Android app for simulated telephone-call conversations with a personal Hermes AI agent.

## Repo
- Target: https://github.com/sarvesh173/service
- License: MIT (proposed default)

## Status
Initial scaffold. Implementation in progress.

## Stack (proposed)
- Android app: Kotlin + Jetpack Compose + Coroutines/Flow
- Min SDK 26, Target SDK 36
- Build: Gradle 9.1.0, AGP 9.0.1, Kotlin 2.0.21

## Modules
- `app` - Android application
- (future) core, data, ui, audio, asr, translation

## Build
```bash
./gradlew :app:assembleDebug
```

## Documentation
See `docs/` for architecture, protocol, and decision records.
