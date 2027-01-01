# Tech Decision

## Chosen stack (v1)
- **Android app (primary):** Kotlin + Jetpack Compose + Coroutines/Flow
- **Min SDK:** 26, **Target:** 36
- **Build:** Gradle 9.1.0, AGP 9.0.1, Kotlin 2.0.21
- **Audio decoding:** Android `MediaCodec`/`MediaExtractor` for MP3/AAC/Opus/FLAC/PCM; custom PCM fallback
- **ASR:** Pluggable interface (sherpa-onnx preferred pending benchmark) — offline
- **Translation:** Pluggable interface (ML Kit / on-device) — offline
- **TTS:** Online provider via Hermes connection (no laptop dependency, §23.10)
- **Storage:** DataStore + EncryptedSharedPreferences (Keystore)
- **Networking:** Ktor client (HTTP + WebSocket) for Hermes API + audio transport

## Comparison (summary)
| Option | Perf | Integration | Battery | Maint | Chosen |
|---|---|---|---|---|---|
| Kotlin+Compose | High | Native | Good | High | Yes |
| Rust via NDK | Very high | Medium | Good | Medium | Only for hot paths (benchmarks pending) |
| Java | High | Native | Good | High | No (Kotlin preferred) |
| Flutter | Medium | Low | Medium | Medium | No (no native Telecom) |

## Reversibility
Each module (audio, asr, translation, tts, hermes-api) is an interface; implementations swappable without touching callers.

## Benchmark harness
`scripts/bench-build.sh` times a clean Kotlin compile as the primary build-perf benchmark; run before/after any toolchain change.