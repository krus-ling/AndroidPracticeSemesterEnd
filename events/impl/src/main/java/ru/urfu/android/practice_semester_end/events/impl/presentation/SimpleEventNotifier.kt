package ru.urfu.android.practice_semester_end.events.impl.presentation

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

class SimpleEventNotifier(
    private val context: Context,
) {
    fun showNotification(event: Event) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "События",
                NotificationManager.IMPORTANCE_HIGH,
            )
            manager.createNotificationChannel(channel)
        }

        val timeText = event.time?.takeIf { it.isNotBlank() }
        val contentText = if (timeText != null) {
            "$timeText — ${event.details}"
        } else {
            event.details
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(event.title)
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(event.id.toInt(), notification)
    }

    private companion object {
        const val CHANNEL_ID = "events_channel"
    }
}