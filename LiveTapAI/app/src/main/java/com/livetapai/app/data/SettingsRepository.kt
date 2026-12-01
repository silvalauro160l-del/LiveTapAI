package com.livetapai.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val defaultMinutes: Int = 10,
    val showOverlay: Boolean = true,
    val vibrateOnFinish: Boolean = true,
)

/** Preferências salvas apenas localmente (SharedPreferences privado do app). */
class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun read() = AppSettings(
        defaultMinutes = prefs.getInt("default_minutes", 10),
        showOverlay = prefs.getBoolean("show_overlay", true),
        vibrateOnFinish = prefs.getBoolean("vibrate_on_finish", true),
    )

    fun update(transform: (AppSettings) -> AppSettings) {
        val new = transform(_settings.value)
        _settings.value = new
        prefs.edit()
            .putInt("default_minutes", new.defaultMinutes)
            .putBoolean("show_overlay", new.showOverlay)
            .putBoolean("vibrate_on_finish", new.vibrateOnFinish)
            .apply()
    }
}
