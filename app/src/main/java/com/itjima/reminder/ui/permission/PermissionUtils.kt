package com.itjima.reminder.ui.permission

import android.content.Context
import androidx.core.app.NotificationManagerCompat

object PermissionUtils {
    fun areNotificationsEnabled(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()
}
