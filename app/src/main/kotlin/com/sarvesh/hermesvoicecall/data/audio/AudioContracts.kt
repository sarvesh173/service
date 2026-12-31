package com.sarvesh.hermesvoicecall.data.audio

/**
 * Provider-neutral audio decoder contract (§7, §7.2).
 * Implementations register by MIME/container/codec detection.
 */
interface AudioDecoder {
    val supportedMimes: Set<String>
    fun canDecode(mime: String, container: String?, codec: String?): Boolean
    /** Decode [bytes] (possibly a chunk) into PCM; returns decoded PCM + updated state. */
    fun decodeChunk(bytes: ByteArray, endOfStream: Boolean): DecodeResult
    fun reset()
}

data class DecodeResult(
    val pcm: ByteArray,
    val sampleRate: Int,
    val channels: Int,
    val bitDepth: Int,
    val consumedBytes: Int,
    val complete: Boolean,
    val error: String? = null,
)

interface AudioPlayer {
    fun enqueue(pcm: ByteArray, sampleRate: Int, channels: Int)
    fun stop()
    fun setRoute(speaker: Boolean)
    fun setMuted(muted: Boolean)
}

interface AudioTransport {
    /** Send a TTS request; returns a flow of audio chunks. */
    fun requestTts(sessionId: String, text: String, formatPref: String = "audio/ogg"): kotlinx.coroutines.flow.Flow<AudioChunk>
    fun cancel(corrId: String)
}

data class AudioChunk(
    val corrId: String,
    val seq: Int,
    val mime: String,
    val sampleRate: Int,
    val channels: Int,
    val bitDepth: Int,
    val payload: ByteArray,
    val complete: Boolean,
)
EOF