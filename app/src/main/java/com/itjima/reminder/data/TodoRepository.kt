package com.itjima.reminder.data

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.itjima.reminder.reminder.AlarmScheduler
import com.itjima.reminder.reminder.ReminderKind
import com.itjima.reminder.reminder.ReminderPlanner
import com.itjima.reminder.reminder.SnoozeOption
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class TodoRepository(
    private val context: Context,
    private val todoDao: TodoDao,
    private val alarmScheduler: AlarmScheduler,
) {

    fun observeActive(): Flow<List<TodoEntity>> = todoDao.observeActive()

    fun observeDone(): Flow<List<TodoEntity>> = todoDao.observeDone()

    suspend fun getById(id: Long): TodoEntity? = todoDao.getById(id)

    suspend fun save(id: Long, title: String, dueAt: Long?) {
        val now = LocalDateTime.now()
        val nowMillis = now.toEpochMilli()
        val existing = if (id != 0L) todoDao.getById(id) else null
        val slots = ReminderPlanner.plan(now, dueAt?.toLocalDateTime())

        if (existing != null) {
            alarmScheduler.cancel(existing.scheduledAlarmIds)
            val alarmIds = alarmScheduler.schedule(id, slots)
            todoDao.update(
                existing.copy(
                    title = title,
                    dueAt = dueAt,
                    scheduledAlarmIds = alarmIds,
                    snoozedUntil = null,
                    remindersAnchoredAt = nowMillis,
                    updatedAt = nowMillis,
                )
            )
        } else {
            val newId = todoDao.insert(
                TodoEntity(
                    title = title,
                    dueAt = dueAt,
                    remindersAnchoredAt = nowMillis,
                    createdAt = nowMillis,
                    updatedAt = nowMillis,
                )
            )
            val alarmIds = alarmScheduler.schedule(newId, slots)
            todoDao.update(todoDao.getById(newId)!!.copy(scheduledAlarmIds = alarmIds))
        }
    }

    suspend fun setDone(id: Long, done: Boolean) {
        val todo = todoDao.getById(id) ?: return
        if (done) {
            alarmScheduler.cancel(todo.scheduledAlarmIds)
            todoDao.update(
                todo.copy(
                    isDone = true,
                    scheduledAlarmIds = emptyList(),
                    snoozedUntil = null,
                    updatedAt = System.currentTimeMillis(),
                )
            )
            NotificationManagerCompat.from(context).cancel(id.toInt())
        } else {
            todoDao.update(todo.copy(isDone = false, updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun delete(id: Long) {
        val todo = todoDao.getById(id) ?: return
        alarmScheduler.cancel(todo.scheduledAlarmIds)
        todoDao.delete(todo)
        NotificationManagerCompat.from(context).cancel(id.toInt())
    }

    suspend fun snooze(id: Long, option: SnoozeOption) {
        val todo = todoDao.getById(id) ?: return
        val now = LocalDateTime.now()
        val snoozeAt = ReminderPlanner.snoozeAt(now, option)
        val alarmId = alarmScheduler.scheduleOne(id, snoozeAt, ReminderKind.CHECK)
        todoDao.update(
            todo.copy(
                scheduledAlarmIds = todo.scheduledAlarmIds + alarmId,
                snoozedUntil = snoozeAt.toEpochMilli(),
                updatedAt = System.currentTimeMillis(),
            )
        )
        NotificationManagerCompat.from(context).cancel(id.toInt())
    }

    private fun Long.toLocalDateTime(): LocalDateTime =
        Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDateTime()

    private fun LocalDateTime.toEpochMilli(): Long =
        this.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
