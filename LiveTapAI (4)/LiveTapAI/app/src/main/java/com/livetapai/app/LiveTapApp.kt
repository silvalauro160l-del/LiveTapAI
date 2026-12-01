package com.livetapai.app

import android.app.Application
import com.livetapai.app.data.HistoryRepository
import com.livetapai.app.data.SettingsRepository
import com.livetapai.app.service.NotificationHelper
import com.livetapai.app.session.SessionManager

class LiveTapApp : Application() {
    lateinit var settings: SettingsRepository
        private set
    lateinit var history: HistoryRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
        history = HistoryRepository(this)
        NotificationHelper.createChannels(this)
        SessionManager.selectMinutes(settings.settings.value.defaultMinutes)
    }
}
