package com.livetapai.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livetapai.app.service.SessionService
import com.livetapai.app.session.SessionManager
import com.livetapai.app.session.SessionStatus
import com.livetapai.app.ui.MainScreen
import com.livetapai.app.ui.theme.LiveTapTheme
import com.livetapai.app.util.canDrawOverlay

class MainActivity : ComponentActivity() {

    private var showOverlayDialog by mutableStateOf(false)

    private val notificationLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { checkOverlayThenStart() }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as LiveTapApp

        setContent {
            LiveTapTheme {
                val state by SessionManager.state.collectAsStateWithLifecycle()
                val settings by app.settings.settings.collectAsStateWithLifecycle()
                val history by app.history.records.collectAsStateWithLifecycle()

                MainScreen(
                    state = state,
                    settings = settings,
                    history = history,
                    onSelectMinutes = { m ->
                        SessionManager.selectMinutes(m)
                        app.settings.update { it.copy(defaultMinutes = m) }
                    },
                    onStart = ::requestStart,
                    onTogglePause = {
                        if (state.status == SessionStatus.RUNNING) SessionManager.pause()
                        else SessionManager.resume()
                    },
                    onStop = { startService(SessionService.intent(this, SessionService.ACTION_STOP)) },
                    onAction = { SessionManager.registerAction(it) },
                    onSettingsChange = { app.settings.update(it) },
                    onClearHistory = { app.history.clear() },
                )

                if (showOverlayDialog) {
                    AlertDialog(
                        onDismissRequest = { showOverlayDialog = false },
                        title = { Text("Janela flutuante") },
                        text = {
                            Text(
                                "Para manter os controles visíveis sobre outros apps, o Android precisa da sua " +
                                    "autorização em \"Exibir sobre outros apps\". Você pode revogá-la quando quiser."
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showOverlayDialog = false
                                startActivity(
                                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                                )
                            }) { Text("Conceder") }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showOverlayDialog = false
                                launchService()
                            }) { Text("Iniciar sem janela") }
                        },
                    )
                }
            }
        }
    }

    private fun requestStart() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            checkOverlayThenStart()
        }
    }

    private fun checkOverlayThenStart() {
        val wantsOverlay = (application as LiveTapApp).settings.settings.value.showOverlay
        if (wantsOverlay && !canDrawOverlay()) showOverlayDialog = true else launchService()
    }

    private fun launchService() {
        ContextCompat.startForegroundService(this, SessionService.intent(this, SessionService.ACTION_START))
    }
}
