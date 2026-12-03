package com.mobiusmuse.innerorbit.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.mobiusmuse.innerorbit.MainActivity
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.overlay.OverlayService

object OrbitNotification {
    const val ID = 1
    private const val CHANNEL = "inner_orbit_active"

    fun create(context: Context): Notification {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(
            CHANNEL, context.getString(R.string.notification_channel), NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        })
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val open = PendingIntent.getActivity(context, 0,
            Intent(context, MainActivity::class.java), flags)
        val disable = PendingIntent.getService(context, 1,
            Intent(context, OverlayService::class.java).setAction(OverlayService.ACTION_DISABLE), flags)
        return Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_orbit)
            .setContentTitle(context.getString(R.string.notification_active))
            .setContentText(context.getString(R.string.notification_body))
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(Notification.CATEGORY_SERVICE)
            .addAction(Notification.Action.Builder(null,
                context.getString(R.string.disable_island), disable).build())
            .build()
    }
}
