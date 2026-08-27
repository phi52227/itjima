package com.itjima.reminder.reminder

object ReminderMessages {

    private val PRE_MESSAGES = listOf(
        "{제목} 해야 할 시간이 다가와요",
        "곧 {제목} 할 시간이에요",
        "{제목}, 잊지 않으셨죠?",
    )

    private val CHECK_MESSAGES = listOf(
        "{제목} 했나요?",
        "{제목}, 아직이죠?",
        "{제목}, 지금 할 시간이에요!",
        "잊지 않으셨죠? {제목}",
    )

    fun pick(kind: ReminderKind, title: String): String {
        val pool = when (kind) {
            ReminderKind.PRE -> PRE_MESSAGES
            ReminderKind.CHECK -> CHECK_MESSAGES
        }
        return pool.random().replace("{제목}", title)
    }
}
