package com.example.otusnotifications

import android.app.Application

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Каналы уведомлений регистрируем при старте приложения: повторный вызов безопасен
        NotificationHelper.createChannels(this)
    }
}
