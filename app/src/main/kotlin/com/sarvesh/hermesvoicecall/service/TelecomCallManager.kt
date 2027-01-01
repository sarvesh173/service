package com.sarvesh.hermesvoicecall.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager

/**
 * Registers the Hermes PhoneAccount and places simulated calls via TelecomManager.
 * PRD §3: outgoing calls initiated by user, incoming calls from Hermes agent,
 * all through Android's supported self-managed calling architecture.
 */
object TelecomCallManager {
    private const val ACCOUNT_ID = "com.sarvesh.hermesvoicecall"

    fun phoneAccountHandle(context: Context): PhoneAccountHandle =
        PhoneAccountHandle(
            ComponentName(context, HermesConnectionService::class.java),
            ACCOUNT_ID,
        )

    /** Register once (idempotent — Telecom ignores duplicate registrations). */
    fun register(context: Context) {
        val telecom = context.getSystemService(TelecomManager::class.java) ?: return
        val handle = phoneAccountHandle(context)
        if (telecom.getPhoneAccount(handle) != null) return

        val account = PhoneAccount.builder(handle, "Hermes Voice Call")
            .setCapabilities(PhoneAccount.CAPABILITY_SELF_MANAGED)
            .build()
        telecom.registerPhoneAccount(account)
    }

    /** Outgoing simulated call (§3.3). Requires CALL_PHONE permission. */
    fun placeOutgoingCall(context: Context, sessionId: String) {
        val telecom = context.getSystemService(TelecomManager::class.java) ?: return
        if (!telecom.getCallCapablePhoneAccounts().contains(phoneAccountHandle(context))) {
            // No Telecom registration → caller should fall back to in-app call screen (§3 UPGRADE)
            return
        }
        val extras = if (Build.VERSION.SDK_INT >= 26) {
            android.os.Bundle().apply {
                putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, phoneAccountHandle(context))
            }
        } else null
        telecom.placeCall(
            android.net.Uri.parse("hermes://session/$sessionId"),
            extras,
        )
    }

    /** True when the Telecom path is usable; false → use in-app call screen fallback. */
    fun telecomAvailable(context: Context): Boolean {
        val telecom = context.getSystemService(TelecomManager::class.java) ?: return false
        return telecom.getPhoneAccount(phoneAccountHandle(context)) != null
    }
}