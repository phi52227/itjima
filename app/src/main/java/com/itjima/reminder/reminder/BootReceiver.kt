package com.itjima.reminder.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.itjima.reminder.ItjimaApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as ItjimaApplication
                val todoDao = app.database.todoDao()
                val alarmScheduler = app.alarmScheduler
                val now = LocalDateTime.now()

                for (todo in todoDao.getAllActive()) {
                    val slots = if (todo.dueAt != null) {
                        ReminderPlanner.plan(now, todo.dueAt.toLocalDateTime())
                    } else {
                        ReminderPlanner.plan(todo.remindersAnchoredAt.toLocalDateTime(), null)
                            .filter { it.triggerAt.isAfter(now) }
                    }
                    val alarmIds = alarmScheduler.schedule(todo.id, slots).toMutableList()

                    val snoozedUntil = todo.snoozedUntil
                    if (snoozedUntil != null && snoozedUntil.toLocalDateTime().isAfter(now)) {
                        alarmIds += alarmScheduler.scheduleOne(
                            todo.id,
                            snoozedUntil.toLocalDateTime(),
                            ReminderKind.CHECK,
                        )
                    }

                    todoDao.update(todo.copy(scheduledAlarmIds = alarmIds))
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun Long.toLocalDateTime(): LocalDateTime =
        Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDateTime()
}
