package com.sarvesh.hermesvoicecall.ui.call

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.requestFocus
import androidx.compose.ui.focus.requestFocusSiblings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.focusable
import androidx.compose.ui.semantics.isFocusable
import androidx.compose.ui.syntax.let
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sarvesh.hermesvoicecall.data.api.HermesInstance
import com.sarvesh.hermesvoicecall.data.api.SessionSummary
import com.sarvesh.hermesvoicecall.di.HermesContext

@Composable
fun CallScreen(
    instance: HermesInstance,
    session: SessionSummary?,
    onAnswer: () -> Unit,
    onReject: () -> Unit,
    onEnd: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var callState by remember { mutableStateOf("idle") }  // idle, ringing, active, disconnecting

    // Expose Telephony possibilities via the Android telecom framework
    // This composable receives simulated call state from the Hermes instance and
    // wires answer/reject to Android Telecom ConnectionService-like behavior.

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (callState) {
            "ringing" -> {
                Text(
                    text = "Incoming call from ${instance.name}",
                    style = MaterialTheme.typography.h6,
                    modifier = Modifier.padding(24.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Button(
                        onClick = onAnswer,
                        modifier = Modifier.size(120.dp),
                    ) {
                        Text("Answer")
                    }
                    Button(
                        onClick = onReject,
                        modifier = Modifier.size(120.dp),
                        tonal = true,
                    ) {
                        Text("Reject")
                    }
                }
            }
            "active" -> {
                Text(
                    text = "Call: ${session?.title ?: session?.id ?: "Hermes"}",
                    style = MaterialTheme.typography.h6,
                    modifier = Modifier.padding(24.dp),
                )
                Button(
                    onClick = onEnd,
                    modifier = Modifier.padding(24.dp),
                    tonal = true,
                ) {
                    Text("End call")
                }
            }
            else -> {
                // idle: show status or wait for incoming call
                Text(
                    text = "Ready — Hermes agent available",
                    style = MaterialTheme.typography.body2,
                    modifier = Modifier.padding(24.dp),
                )
            }
        }
    }

    // Detect call state changes from Hermes connection
    // In a full impl this would observe a Flow<CallState> from the Hermes API client
    // and react to incoming/active/ended events from the Android telecom framework.
    Unit
}