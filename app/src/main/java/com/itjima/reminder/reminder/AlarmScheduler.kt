package com.itjima.reminder.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.itjima.reminder.data.SettingsStore
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmScheduler(
    private val context: Context,
    private val settingsStore: SettingsStore,
) {

    companion object {
        const val EXTRA_TODO_ID = "todoId"
        const val EXTRA_KIND = "kind"
    }

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    suspend fun schedule(todoId: Long, slots: List<ReminderSlot>): List<Int> {
        val now = LocalDateTime.now()
        val alarmIds = mutableListOf<Int>()
        for (slot in slots) {
            if (slot.triggerAt.isBefore(now)) continue
            alarmIds += scheduleOne(todoId, slot.triggerAt, slot.kind)
        }
        return alarmIds
    }

    suspend fun scheduleOne(todoId: Long, at: LocalDateTime, kind: ReminderKind): Int {
        val alarmId = settingsStore.nextAlarmId()
        val pendingIntent = buildPendingIntent(alarmId) {
            putExtra(EXTRA_TODO_ID, todoId)
            putExtra(EXTRA_KIND, kind.name)
        }
        val triggerAtMillis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        return alarmId
    }

    fun cancel(alarmIds: List<Int>) {
        for (alarmId in alarmIds) {
            val pendingIntent = buildPendingIntent(alarmId)
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun buildPendingIntent(alarmId: Int, configureExtras: Intent.() -> Unit = {}): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply(configureExtras)
        return PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
