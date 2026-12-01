package com.livetapai.app.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTime(ms: Long): String {
    val total = ((ms + 999) / 1000).toInt().coerceAtLeast(0)
    return "%02d:%02d".format(total / 60, total % 60)
}

fun formatSeconds(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)

fun formatDateTime(ts: Long): String =
    SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR")).format(Date(ts))

fun Context.canDrawOverlay(): Boolean = Settings.canDrawOverlays(this)

fun Context.vibrateDone() {
    val vibrator = if (Build.VERSION.SDK_INT >= 31) {
        getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION") getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
    vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), -1))
}
