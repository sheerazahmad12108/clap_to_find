package com.example.findmydevice.utils

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        val testDeviceIds = listOf("")
        val config = RequestConfiguration.Builder()
            .setTestDeviceIds(testDeviceIds)
            .build()
        MobileAds.setRequestConfiguration(config)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "my_channel",
                "My Foreground Service Notification",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val notificationManager =
                getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)

            val channelAlarm = NotificationChannel(
                "my_channel_alarm",
                "My Foreground Service Notification_alarm",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val notificationManagerAlarm =
                getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManagerAlarm.createNotificationChannel(channelAlarm)
        }

    }
}