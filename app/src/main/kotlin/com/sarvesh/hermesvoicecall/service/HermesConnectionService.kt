package com.sarvesh.hermesvoicecall.service

import android.net.Uri
import android.os.Bundle
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager

/**
 * Self-managed ConnectionService implementing PRD §3: simulated calls over the
 * Android Telecom framework — independent of the cellular carrier.
 *
 * Handles incoming (from Hermes agent) and outgoing (user-initiated) simulated
 * calls with answer/reject/disconnect/mute state tracked per Connection.
 * Audio routing itself stays provider-neutral (see data.audio.AudioContracts).
 */
class HermesConnectionService : ConnectionService() {

    companion object {
        /** Active connection keyed by telecom call ID, for status queries + mute/speaker control. */
        @JvmStatic
        val activeConnections = mutableMapOf<String, HermesConnection>()
    }

    override fun onCreateOutgoingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?,
    ): Connection {
        val conn = HermesConnection(this, request?.address?.toString() ?: "hermes")
        conn.setInitializing()
        activeConnections[conn.callId] = conn
        return conn
    }

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?,
    ): Connection {
        val conn = HermesConnection(this, request?.address?.toString() ?: "hermes")
        conn.setRinging()
        activeConnections[conn.callId] = conn
        return conn
    }
}

/**
 * One simulated call. Lifecycle: ringing → active → disconnected.
 * Mute is tracked in [setMuted]; speaker routing delegated to AudioManager at UI layer.
 */
class HermesConnection(
    private val service: HermesConnectionService,
    val callId: String,
) : Connection() {

    init {
        setConnectionCapabilities(CAPABILITY_SUPPORT_HOLD or CAPABILITY_MUTE)
        setAddress(Uri.parse("hermes://session/$callId"), TelecomManager.PRESENTATION_ALLOWED)
        setCallerDisplayName("Hermes Agent", TelecomManager.PRESENTATION_ALLOWED)
    }

    override fun onAnswer() {
        setActive()
    }

    override fun onReject() {
        setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
        HermesConnectionService.activeConnections.remove(callId)
        destroy()
    }

    override fun onDisconnect() {
        setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
        HermesConnectionService.activeConnections.remove(callId)
        destroy()
    }

    override fun onAbort() {
        setDisconnected(DisconnectCause(DisconnectCause.CANCELED))
        HermesConnectionService.activeConnections.remove(callId)
        destroy()
    }

    override fun onPlayDtmfTone(c: Char) { /* no-op: not a PSTN call */ }
    override fun onStopDtmfTone() { /* no-op */ }
}