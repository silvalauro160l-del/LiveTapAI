package com.livetapai.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.livetapai.app.MainActivity
import com.livetapai.app.R
import com.livetapai.app.session.SessionState
import com.livetapai.app.session.SessionStatus
import com.livetapai.app.util.formatTime

object NotificationHelper {
    const val CHANNEL_SESSION = "session"
    const val CHANNEL_DONE = "done"
    const val ID_SESSION = 1001
    const val ID_DONE = 1002

    fun createChannels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_SESSION, "Sessão ativa", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Mostrada enquanto uma sessão estiver em andamento"
                setShowBadge(false)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_DONE, "Sessão concluída", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Aviso quando o tempo da sessão termina"
            }
        )
    }

    private fun openApp(ctx: Context) = PendingIntent.getActivity(
        ctx, 0,
        Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun serviceAction(ctx: Context, action: String, code: Int) = PendingIntent.getService(
        ctx, code, SessionService.intent(ctx, action),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    fun buildSession(ctx: Context, s: SessionState): Notification {
        val paused = s.status == SessionStatus.PAUSED
        return NotificationCompat.Builder(ctx, CHANNEL_SESSION)
            .setSmallIcon(R.drawable.ic_stat_tap)
            .setContentTitle(if (paused) "Live Tap AI · Pausado" else "Live Tap AI · Sessão ativa")
            .setContentText("Restante ${formatTime(s.remainingMillis)} · ${s.actionCount} ações manuais")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(openApp(ctx))
            .addAction(
                0,
                if (paused) "Retomar" else "Pausar",
                serviceAction(ctx, if (paused) SessionService.ACTION_RESUME else SessionService.ACTION_PAUSE, 1),
            )
            .addAction(0, "ENCERRAR", serviceAction(ctx, SessionService.ACTION_STOP, 2))
            .build()
    }

    fun notifyFinished(ctx: Context, s: SessionState) {
        val n = NotificationCompat.Builder(ctx, CHANNEL_DONE)
            .setSmallIcon(R.drawable.ic_stat_tap)
            .setContentTitle("Sessão concluída")
            .setContentText("${s.selectedMinutes} min · ${s.actionCount} ações manuais registradas")
            .setAutoCancel(true)
            .setContentIntent(openApp(ctx))
            .build()
        runCatching { ctx.getSystemService(NotificationManager::class.java).notify(ID_DONE, n) }
    }
}
