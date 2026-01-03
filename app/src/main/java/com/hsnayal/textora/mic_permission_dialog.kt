package com.hsnayal.textora

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun MicPermissionDialog(
    onContinue: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {}, // ❌ non-dismissable

        title = {
            Text("Microphone Permission Required")
        },

        text = {
            Text(
                "Textora needs microphone access to convert your speech into text.\n\n" + "Please allow microphone permission to continue using the app."
            )
        },

        confirmButton = {
            Button(onClick = onContinue) {
                Text("Continue")
            }
        },

        dismissButton = {} // ❌ no cancel button
    )
}