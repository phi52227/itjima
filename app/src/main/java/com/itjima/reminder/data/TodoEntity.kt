package com.itjima.reminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueAt: Long?,
    val isDone: Boolean = false,
    val scheduledAlarmIds: List<Int> = emptyList(),
    val snoozedUntil: Long? = null,
    val remindersAnchoredAt: Long,
    val createdAt: Long,
    val updatedAt: Long,
)
