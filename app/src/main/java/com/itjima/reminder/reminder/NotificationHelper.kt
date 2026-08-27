package com.itjima.reminder.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.itjima.reminder.MainActivity
import com.itjima.reminder.data.TodoEntity

object NotificationHelper {
    const val CHANNEL_ID = "todo-reminders"
    const val ACTION_DONE = "com.itjima.reminder.action.DONE"
    const val ACTION_SNOOZE = "com.itjima.reminder.action.SNOOZE"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID, "할 일 리마인더", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            enableVibration(true)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    fun show(context: Context, todo: TodoEntity, kind: ReminderKind) {
        val notificationId = todo.id.toInt()
        val title = ReminderMessages.pick(kind, todo.title)

        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java).apply {
                putExtra(AlarmScheduler.EXTRA_TODO_ID, todo.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val doneAction = NotificationCompat.Action.Builder(
            0,
            "완료",
            buildActionPendingIntent(context, notificationId * 2, ACTION_DONE, todo.id),
        ).build()

        val snoozeAction = NotificationCompat.Action.Builder(
            0,
            "10분 스누즈",
            buildActionPendingIntent(context, notificationId * 2 + 1, ACTION_SNOOZE, todo.id),
        ).build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(com.itjima.reminder.R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .addAction(doneAction)
            .addAction(snoozeAction)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // 알림 권한이 없으면 알림을 띄우지 않고 조용히 무시
        }
    }

    private fun buildActionPendingIntent(
        context: Context,
        requestCode: Int,
        action: String,
        todoId: Long,
    ): PendingIntent {
        val intent = Intent(context, ActionReceiver::class.java).apply {
            this.action = action
            putExtra(AlarmScheduler.EXTRA_TODO_ID, todoId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
