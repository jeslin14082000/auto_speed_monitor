package com.project.autospeedmonitor.data.notification

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.project.autospeedmonitor.domain.manager.AppNotificationManager
import javax.inject.Inject

class AppNotificationManagerImpl @Inject constructor(
    private val context: Context
) : AppNotificationManager {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        private const val SPEED_ALERT_CHANNEL_ID = "speed_alert_channel"
        private const val SPEED_ALERT_CHANNEL_NAME = "Speed Alerts"
        private const val IGNITION_ALERT_CHANNEL_ID = "ignition_alert_channel"
        private const val IGNITION_ALERT_CHANNEL_NAME = "Ignition Alerts"

        private const val SPEED_NOTIFICATION_ID = 1001
        private const val IGNITION_NOTIFICATION_ID = 1002
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val speedChannel = NotificationChannel(
                SPEED_ALERT_CHANNEL_ID,
                SPEED_ALERT_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for speed limit exceeding."
            }
            val ignitionChannel = NotificationChannel(
                IGNITION_ALERT_CHANNEL_ID,
                IGNITION_ALERT_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications for ignition status changes."
            }
            notificationManager.createNotificationChannel(speedChannel)
            notificationManager.createNotificationChannel(ignitionChannel)
        }
    }

    override fun showSpeedAlert(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, SPEED_ALERT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(SPEED_NOTIFICATION_ID, notification)
    }

    override fun showIgnitionAlert(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, IGNITION_ALERT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(IGNITION_NOTIFICATION_ID, notification)
    }


}