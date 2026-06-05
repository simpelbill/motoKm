package com.motokm.app.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.motokm.app.MainActivity
import com.motokm.app.R
import com.motokm.app.data.VehicleEntity
import com.motokm.app.domain.toStats
import com.motokm.app.ui.util.formatKm
import kotlin.math.max

class ReminderNotifier(private val context: Context) {

    private val notificationManager = NotificationManagerCompat.from(context)

    init {
        createChannel()
    }

    fun maybeNotify(vehicle: VehicleEntity) {
        val stats = vehicle.toStats()
        if (!stats.shouldRemind) return
        if (!canPostNotifications()) return

        val remaining = max(0L, stats.remainingRangeKm)
        val title = context.getString(R.string.app_name)
        val text = if (remaining <= 0L) {
            "「${vehicle.name}」本周期续航已用尽，建议尽快充电"
        } else {
            "「${vehicle.name}」剩余约 ${formatKm(remaining)} 公里，请及时充电"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(
                androidx.core.app.TaskStackBuilder.create(context).run {
                    addNextIntent(
                        android.content.Intent(context, MainActivity::class.java).apply {
                            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                                android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
                        },
                    )
                    getPendingIntent(0, android.app.PendingIntent.FLAG_IMMUTABLE)
                },
            )
            .build()

        notificationManager.notify(vehicle.id.toInt(), notification)
    }

    fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return notificationManager.areNotificationsEnabled()
        }
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notification_channel_desc)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "range_reminder"
    }
}
