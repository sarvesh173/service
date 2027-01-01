# Hermes Voice Call

Open-source Android app for simulated telephone-call conversations with a personal Hermes AI agent.

## Repo
- GitHub: https://github.com/sarvesh173/service
- Branch: main
- Clone: `git clone https://github.com/sarvesh173/service.git`

## Status
Codebase scaffolded and compiles (Kotlin + AGP 9.0.1 + SDK 36). Core data contracts, Hermes API client (HttpURLConnection), and audio interfaces are implemented. Simulated call UI pending Compose toolchain alignment.

## Tech Stack
- **Language:** Kotlin 2.0.21
- **Build:** Gradle 9.1.0, Android Gradle Plugin 9.0.1
- **Min SDK:** 26, **Target SDK:** 36
- **UI:** Jetpack Compose (Material 3) — scaffold added, Compose APIs pending toolchain match
- **Hermes API:** Official API Server over HttpURLConnection, bearer-key auth; no laptop TTS dependency (§23.10 override)
- **Audio:** Provider-independent decoder/player contracts (`AudioDecoder`, `AudioChunk`); format families: Opus, MP3, AAC, PCM/WAV, FLAC
- **Storage:** EncryptedSharedPreferences + Android Keystore (per §16)
- **Network:** Direct Hermes API Server comms; Tailscale for private-network access

## Build
```bash
./gradlew :app:compileDebugKotlin   # compiles clean
```
Full `assembleDebug` pending Gradle/toolchain resolution (currently hangs at `mergeDebugGlobalSynthetics` with 1-worker box; see troubleshooting).

## License
MIT (per §22.1 default; see LICENSE file).

## Quick Start (once build resolves)
1. Add a Hermes instance (server address + API port + bearer key) via the app's instance management UI.
2. Authenticate against the server's `/api/health` and `/api/capabilities` endpoints.
3. List sessions, resume an existing session, or start a new one.
4. Simulated incoming/outgoing calls wired to Android Telecom (`ConnectionService`).
5. Audio streams flow through the provider-independent ingestion & playback layer.
```

## Documentation
See `docs/` for architecture, protocol, and decision records.
