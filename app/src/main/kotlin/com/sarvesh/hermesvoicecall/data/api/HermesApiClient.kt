package com.sarvesh.hermesvoicecall.data.api

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Dependency-free Hermes API client (HttpURLConnection).
 * Streaming uses chunked transfer encoding read line-by-line.
 */
class HermesApiClient(
    private val instance: HermesInstance,
) : HermesApi {

    private val base: String
        get() = "${instance.serverAddress.trimEnd('/')}:${instance.apiPort}"

    private fun open(path: String, method: String = "GET"): HttpURLConnection {
        val url = URL("$base$path")
        val c = url.openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 15_000
        c.readTimeout = 60_000
        c.setRequestProperty("Authorization", "Bearer ${instance.bearerKey}")
        c.setRequestProperty("Accept", "application/json")
        return c
    }

    override suspend fun health(): Boolean = try {
        val c = open("/api/health")
        c.responseCode in 200..299
    } catch (_: Exception) { false }

    override suspend fun capabilities(): HermesCapabilities {
        return try {
            val c = open("/api/capabilities")
            val body = c.inputStream.bufferedReader().readText()
            val j = JSONObject(body)
            HermesCapabilities(
                apiVersion = j.optString("api_version", "unknown"),
                streaming = j.optBoolean("streaming", true),
                cancellation = j.optBoolean("cancellation", false),
                sessions = j.optBoolean("sessions", true),
                tts = j.optBoolean("tts", true),
            )
        } catch (_: Exception) { HermesCapabilities() }
    }

    override suspend fun listSessions(offset: Int, limit: Int): List<SessionSummary> {
        val c = open("/api/sessions?offset=$offset&limit=$limit")
        val body = c.inputStream.bufferedReader().readText()
        val arr = JSONArray(body)
        val out = mutableListOf<SessionSummary>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(SessionSummary(
                id = o.getString("id"),
                title = o.optString("title").takeIf { it.isNotEmpty() && it != "null" },
                updatedAt = o.optLong("updated_at", 0L),
                messageCount = o.optInt("message_count", 0),
            ))
        }
        return out
    }

    override suspend fun getSession(id: String): SessionSummary {
        val c = open("/api/sessions/$id")
        val o = JSONObject(c.inputStream.bufferedReader().readText())
        return SessionSummary(o.getString("id"), o.optString("title").takeIf { it.isNotEmpty() && it != "null" }, o.optLong("updated_at", 0), o.optInt("message_count", 0))
    }

    override suspend fun getMessages(sessionId: String, offset: Int, limit: Int): List<ChatMessage> {
        val c = open("/api/sessions/$sessionId/messages?offset=$offset&limit=$limit")
        val arr = JSONArray(c.inputStream.bufferedReader().readText())
        val out = mutableListOf<ChatMessage>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(ChatMessage(o.optString("role", "assistant"), o.optString("content", ""), o.optLong("timestamp", 0)))
        }
        return out
    }

    override suspend fun createSession(title: String?): SessionSummary {
        val c = open("/api/sessions", "POST")
        c.doOutput = true
        c.setRequestProperty("Content-Type", "application/json")
        val payload = JSONObject().apply { if (title != null) put("title", title) }.toString()
        c.outputStream.write(payload.toByteArray())
        val o = JSONObject(c.inputStream.bufferedReader().readText())
        return SessionSummary(o.getString("id"), o.optString("title").takeIf { it.isNotEmpty() && it != "null" }, o.optLong("updated_at", 0), 0)
    }

    override fun chatStream(sessionId: String, message: String): kotlinx.coroutines.flow.Flow<String> =
        kotlinx.coroutines.flow.flow {
            val c = open("/api/sessions/$sessionId/chat/stream", "POST")
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            c.outputStream.write(JSONObject().put("message", message).toString().toByteArray())
            val reader = BufferedReader(InputStreamReader(c.inputStream))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val l = line!!.trim()
                if (l.isEmpty()) continue
                // SSE-style: "data: {...}" or raw chunk
                val payload = if (l.startsWith("data:")) l.removePrefix("data:").trim() else l
                if (payload == "[DONE]") break
                try {
                    val j = JSONObject(payload)
                    val text = j.optString("content", j.optString("text", ""))
                    if (text.isNotEmpty()) emit(text)
                } catch (_: Exception) {
                    emit(payload)
                }
            }
            reader.close()
        }

    override suspend fun cancelRun(sessionId: String): Boolean = try {
        val c = open("/api/sessions/$sessionId/cancel", "POST")
        c.responseCode in 200..299
    } catch (_: Exception) { false }
}