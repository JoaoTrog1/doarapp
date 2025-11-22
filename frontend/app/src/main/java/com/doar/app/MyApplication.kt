package com.doar.app

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration
import java.io.File
@HiltAndroidApp
class MyApplication : Application(){
    override fun onCreate() {
        super.onCreate()

        Configuration.getInstance().apply {
            val osmCache = File(cacheDir, "osm")
            osmdroidTileCache = osmCache

            userAgentValue = "doar.app/1.0"
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Notificações Gerais"
            val descriptionText = "Canal para notificações gerais do aplicativo"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("general_channel_id", name, importance).apply {
                description = descriptionText
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val notificationManager: NotificationManager =
                getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}