package com.sarvesh.hermesvoicecall.data

import com.sarvesh.hermesvoicecall.data.api.*

/**
 * SessionRepository implements §6 (Sessions & Conversation History) and §6.1
 * (Tap-to-Resume Voice Conversation).
 *
 * Responsibilities (plain Kotlin types — no Flow/MutableLiveData dependency):
 * - Listing, pagination, switching sessions via HermesApi
 * - Resuming an existing session (preserving original session ID) — §6.1
 * - New session creation
 * - History caching with TTL
 * - Single-instance access from UI layer
 *
 * The HermesApi client is set after the HermesInstance configuration is loaded;
 * it is initialized before any API calls are made.
 */
object SessionRepository {
    /** Hermes API client — set after instance config is available. */
    lateinit var api: HermesApi

    /** Current selected session; null = no session active. */
    @Volatile var currentSession: SessionSummary? = null

    /** All known sessions, paginated from the server. */
    var sessions: List<SessionSummary> = emptyList()

    /** History cache per session ID; stale when laptop reconnects. */
    private val history = mutableMapOf<String, List<ChatMessage>>()

    /** Invalidate history for a session (e.g., after laptop restart). */
    fun invalidateHistory(sessionId: String) {
        history.remove(sessionId)
    }

    /** Refresh the session list from the server. */
    suspend fun refreshSessions() {
        sessions = api.listSessions(0, 50)
    }

    /** Select a session by ID, preserving its original session ID. */
    suspend fun selectSession(id: String): SessionSummary {
        val selected = sessions.find { it.id == id }
            ?: throw IllegalArgumentException("Session $id not found in cached list")
        currentSession = selected
        // Pre-cache history so §6.1 resume doesn't need an immediate round-trip
        history.getOrPut(id) { api.getMessages(id, 0, 200) }
        return selected
    }

    /** Create a new Hermes session and select it. */
    suspend fun createSession(title: String?): SessionSummary {
        val created = api.createSession(title)
        currentSession = created
        history[created.id] = emptyList()
        return created
    }

    /** Send a user-initiated resume message in the active session ( §6.1 ).
     *  Does NOT create a new session; the agent receives original context via
     *  existing Hermes session infra.
     */
    suspend fun sendResumeMessage(message: String) {
        currentSession?.let { api.chatStream(it.id, message) }
    }

    /** Get cached history for a session, or fetch fresh from the server. */
    suspend fun getHistory(sessionId: String): List<ChatMessage> {
        val cached = history[sessionId]
        if (cached != null && cached.isNotEmpty()) return cached
        val fresh = api.getMessages(sessionId, 0, 200)
        history[sessionId] = fresh
        return fresh
    }
}