package com.sarvesh.hermesvoicecall.data.api

import kotlinx.coroutines.flow.Flow

/**
 * Capabilities negotiated at connect time (§4, §5).
 */
data class HermesCapabilities(
    val apiVersion: String = "unknown",
    val streaming: Boolean = true,
    val cancellation: Boolean = false,
    val sessions: Boolean = true,
    val tts: Boolean = true,
)

data class HermesInstance(
    val id: String,
    val name: String,
    val serverAddress: String,
    val apiPort: Int,
    val bearerKey: String,
    val dashboardAddress: String? = null,
    val ttsAddress: String? = null,
)

data class SessionSummary(
    val id: String,
    val title: String?,
    val updatedAt: Long,
    val messageCount: Int,
)

data class ChatMessage(
    val role: String,
    val content: String,
    val timestamp: Long,
)

interface HermesApi {
    suspend fun health(): Boolean
    suspend fun capabilities(): HermesCapabilities
    suspend fun listSessions(offset: Int = 0, limit: Int = 50): List<SessionSummary>
    suspend fun getSession(id: String): SessionSummary
    suspend fun getMessages(sessionId: String, offset: Int = 0, limit: Int = 100): List<ChatMessage>
    suspend fun createSession(title: String? = null): SessionSummary
    fun chatStream(sessionId: String, message: String): Flow<String>
    suspend fun cancelRun(sessionId: String): Boolean
}
EOF