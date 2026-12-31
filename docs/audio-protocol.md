# Audio Protocol (v1)

Binary frames over WebSocket between phone and online TTS provider (via Hermes connection).

## Frame types
- `0x01` REQUEST {session_id, text, provider_hint, format_pref, corr_id}
- `0x02` AUDIO_CHUNK {corr_id, seq, mime, sample_rate, channels, bit_depth, payload}
- `0x03` COMPLETE {corr_id, total_chunks}
- `0x04` CANCEL {corr_id}
- `0x05` ERROR {corr_id, code, message}
- `0x06` HEARTBEAT {ts}

## Rules
- Audio payload is raw bytes (not base64).
- First chunk carries format metadata; subsequent chunks may omit (inherited).
- Phone decodes incrementally; no full-file download before playback.
- Reconnection resumes via last received seq per corr_id.
EOF