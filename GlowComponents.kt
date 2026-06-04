package com.maitra.maitragpt

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MaitraApplication : Application() {
    companion object {
        const val CHANNEL_ID_ASSISTANT = "maitra_assistant_channel"
        const val NOTIF_ID_FOREGROUND = 1001
    }
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            NotificationChannel(
                CHANNEL_ID_ASSISTANT,
                "MaitraGPT Assistant",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "MaitraGPT running in background"
                setShowBadge(false)
                manager.createNotificationChannel(this)
            }
        }
    }
}
