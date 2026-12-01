package com.livetapai.app.service

import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.livetapai.app.LiveTapApp
import com.livetapai.app.data.SessionRecord
import com.livetapai.app.overlay.OverlayController
import com.livetapai.app.session.SessionManager
import com.livetapai.app.session.SessionStatus
import com.livetapai.app.util.canDrawOverlay
import com.livetapai.app.util.vibrateDone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Foreground Service: mantém a sessão viva em segundo plano, exibe a notificação
 * persistente (com Pausar/Retomar e ENCERRAR) e gerencia a janela flutuante.
 * Só é iniciado por um toque explícito do usuário em INICIAR.
 */
class SessionService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observer: Job? = null
    private var overlay: OverlayController? = null
    private var closed = false

    private val app get() = application as LiveTapApp

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> begin()
            ACTION_PAUSE -> SessionManager.pause()
            ACTION_RESUME -> SessionManager.resume()
            ACTION_STOP -> if (observer == null) stopSelf() else finish(completed = false)
            else -> if (observer == null) stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun begin() {
        if (observer != null) return
        SessionManager.start()
        startAsForeground(NotificationHelper.buildSession(this, SessionManager.state.value))

        if (app.settings.settings.value.showOverlay && canDrawOverlay()) {
            overlay = OverlayController(
                context = this,
                onStop = { finish(completed = false) },
            ).also { runCatching { it.show() } }
        }

        observer = scope.launch {
            SessionManager.state
                .map { Triple(it.status, (it.remainingMillis + 999) / 1000, it.actionCount) }
                .distinctUntilChanged()
                .collect {
                    val s = SessionManager.state.value
                    when (s.status) {
                        SessionStatus.FINISHED -> finish(completed = true)
                        SessionStatus.IDLE -> if (!closed) finish(completed = false)
                        else -> getSystemService(NotificationManager::class.java)
                            .notify(NotificationHelper.ID_SESSION, NotificationHelper.buildSession(this@SessionService, s))
                    }
                }
        }
    }

    private fun finish(completed: Boolean) {
        if (closed) return
        closed = true
        val s = SessionManager.state.value
        if (s.status != SessionStatus.IDLE && s.elapsedMillis >= 1000) {
            app.history.add(
                SessionRecord(
                    startedAt = s.startedAt,
                    plannedMinutes = s.selectedMinutes,
                    elapsedSeconds = (s.elapsedMillis / 1000).toInt(),
                    actions = s.actionCount,
                    completed = completed,
                )
            )
        }
        if (completed) {
            if (app.settings.settings.value.vibrateOnFinish) runCatching { vibrateDone() }
        } else {
            SessionManager.stop()
        }
        overlay?.hide()
        overlay = null
        observer?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        if (completed) NotificationHelper.notifyFinished(this, s)
        stopSelf()
    }

    private fun startAsForeground(n: Notification) {
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NotificationHelper.ID_SESSION, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NotificationHelper.ID_SESSION, n)
        }
    }

    override fun onDestroy() {
        if (!closed && SessionManager.state.value.isActive) finish(completed = false)
        overlay?.hide()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.livetapai.app.START"
        const val ACTION_PAUSE = "com.livetapai.app.PAUSE"
        const val ACTION_RESUME = "com.livetapai.app.RESUME"
        const val ACTION_STOP = "com.livetapai.app.STOP"

        fun intent(ctx: Context, action: String) =
            Intent(ctx, SessionService::class.java).setAction(action)
    }
}
