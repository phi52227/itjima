package com.itjima.reminder.reminder

import java.time.LocalDateTime
import java.time.LocalTime

object ReminderPlanner {

    private val QUIET_START: LocalTime = LocalTime.of(23, 0)
    private val QUIET_END: LocalTime = LocalTime.of(7, 0)

    fun plan(now: LocalDateTime, dueAt: LocalDateTime?): List<ReminderSlot> {
        val slots = if (dueAt != null) planWithDueDate(now, dueAt) else planWithoutDueDate(now)
        return slots.distinctBy { it.triggerAt }
    }

    private fun planWithDueDate(now: LocalDateTime, dueAt: LocalDateTime): List<ReminderSlot> {
        val slots = mutableListOf<ReminderSlot>()

        val oneHourBefore = dueAt.minusHours(1)
        if (!now.isAfter(oneHourBefore)) {
            slots += ReminderSlot(oneHourBefore, ReminderKind.PRE)
        }

        val thirtyMinBefore = dueAt.minusMinutes(30)
        if (!now.isAfter(thirtyMinBefore)) {
            slots += ReminderSlot(thirtyMinBefore, ReminderKind.PRE)
        }

        slots += ReminderSlot(dueAt, ReminderKind.CHECK)

        val thirtyMinAfter = dueAt.plusMinutes(30)
        slots += ReminderSlot(thirtyMinAfter, ReminderKind.CHECK)
        slots += ReminderSlot(nextMorningNine(thirtyMinAfter), ReminderKind.CHECK)

        return slots
    }

    private fun planWithoutDueDate(now: LocalDateTime): List<ReminderSlot> {
        return listOf(
            ReminderSlot(shiftOutOfQuietHours(now.plusMinutes(30)), ReminderKind.CHECK),
            ReminderSlot(shiftOutOfQuietHours(now.plusHours(1)), ReminderKind.CHECK),
            ReminderSlot(shiftOutOfQuietHours(now.plusHours(3)), ReminderKind.CHECK),
            ReminderSlot(nextMorningNine(now.plusHours(3)), ReminderKind.CHECK),
        )
    }

    fun nextMorningNine(from: LocalDateTime): LocalDateTime {
        val todayNine = from.toLocalDate().atTime(9, 0)
        return if (from.isBefore(todayNine)) todayNine else todayNine.plusDays(1)
    }

    fun tomorrowMorningNine(from: LocalDateTime): LocalDateTime {
        return from.toLocalDate().plusDays(1).atTime(9, 0)
    }

    fun shiftOutOfQuietHours(at: LocalDateTime): LocalDateTime {
        val time = at.toLocalTime()
        return when {
            !time.isBefore(QUIET_START) -> at.toLocalDate().plusDays(1).atTime(7, 0)
            time.isBefore(QUIET_END) -> at.toLocalDate().atTime(7, 0)
            else -> at
        }
    }

    fun snoozeAt(now: LocalDateTime, option: SnoozeOption): LocalDateTime {
        return when (option) {
            SnoozeOption.MIN_5 -> now.plusMinutes(5)
            SnoozeOption.MIN_10 -> now.plusMinutes(10)
            SnoozeOption.MIN_30 -> now.plusMinutes(30)
            SnoozeOption.HOUR_1 -> now.plusHours(1)
            SnoozeOption.TOMORROW_MORNING -> tomorrowMorningNine(now)
        }
    }
}
