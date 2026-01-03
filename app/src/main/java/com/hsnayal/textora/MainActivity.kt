package com.hsnayal.textora

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                var showPermissionDialog by remember {
                    mutableStateOf(
                        ContextCompat.checkSelfPermission(
                            this, Manifest.permission.RECORD_AUDIO
                        ) != PackageManager.PERMISSION_GRANTED
                    )
                }

                // 🔑 Permission launcher
                val micPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { granted ->
                    showPermissionDialog = !granted
                }

                if (showPermissionDialog) {
                    MicPermissionDialog(
                        onContinue = {
                            micPermissionLauncher.launch(
                                Manifest.permission.RECORD_AUDIO
                            )
                        })
                }

                // Main app UI
                if (!showPermissionDialog) {
                    TextoraApp()
                }
            }
        }
    }
}