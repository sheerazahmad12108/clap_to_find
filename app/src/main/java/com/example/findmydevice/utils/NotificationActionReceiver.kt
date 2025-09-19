package com.example.findmydevice.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationActionReceiver : BroadcastReceiver() {


    override fun onReceive(context: Context?, intent: Intent?) {
        val action = intent?.action
        if (action == Actions.STOP.toString()) {
            // Update UI here
            // For example, send a broadcast or use a shared ViewModel
        }
    }
}