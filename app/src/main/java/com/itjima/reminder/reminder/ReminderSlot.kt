package com.itjima.reminder.reminder

import java.time.LocalDateTime

enum class ReminderKind { PRE, CHECK }

data class ReminderSlot(val triggerAt: LocalDateTime, val kind: ReminderKind)

enum class SnoozeOption { MIN_5, MIN_10, MIN_30, HOUR_1, TOMORROW_MORNING }
