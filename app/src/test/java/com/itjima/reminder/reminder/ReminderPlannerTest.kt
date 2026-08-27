package com.itjima.reminder.reminder

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ReminderPlannerTest {

    // --- plan(): 마감 있는 경우 ---

    @Test
    fun `마감까지 3시간 남으면 슬롯 5개`() {
        val due = LocalDateTime.of(2026, 1, 1, 15, 0)
        val now = due.minusHours(3)
        val slots = ReminderPlanner.plan(now, due)
        assertEquals(
            listOf(
                due.minusHours(1) to ReminderKind.PRE,
                due.minusMinutes(30) to ReminderKind.PRE,
                due to ReminderKind.CHECK,
                due.plusMinutes(30) to ReminderKind.CHECK,
                ReminderPlanner.nextMorningNine(due.plusMinutes(30)) to ReminderKind.CHECK,
            ),
            slots.map { it.triggerAt to it.kind },
        )
    }

    @Test
    fun `마감까지 45분 남으면 1시간 전 슬롯 제외하고 4개`() {
        val due = LocalDateTime.of(2026, 1, 1, 15, 0)
        val now = due.minusMinutes(45)
        val slots = ReminderPlanner.plan(now, due)
        assertEquals(4, slots.size)
        assertFalse(slots.any { it.triggerAt == due.minusHours(1) })
        assert(slots.any { it.triggerAt == due.minusMinutes(30) })
    }

    @Test
    fun `마감까지 10분 남으면 사전 알림 모두 제외하고 3개`() {
        val due = LocalDateTime.of(2026, 1, 1, 15, 0)
        val now = due.minusMinutes(10)
        val slots = ReminderPlanner.plan(now, due)
        assertEquals(3, slots.size)
        assertEquals(
            setOf(due, due.plusMinutes(30), ReminderPlanner.nextMorningNine(due.plusMinutes(30))),
            slots.map { it.triggerAt }.toSet(),
        )
    }

    @Test
    fun `마감이 23시면 +30분이 방해금지여도 밀리지 않고 그대로`() {
        val due = LocalDateTime.of(2026, 1, 1, 23, 0)
        val now = due.minusHours(3)
        val slots = ReminderPlanner.plan(now, due)
        assert(slots.any { it.triggerAt == LocalDateTime.of(2026, 1, 1, 23, 30) })
    }

    // --- plan(): 마감 없는 경우 ---

    @Test
    fun `14시 저장 시 14시30분, 15시, 17시, 다음날 9시`() {
        val now = LocalDateTime.of(2026, 1, 1, 14, 0)
        val slots = ReminderPlanner.plan(now, null)
        assertEquals(
            setOf(
                LocalDateTime.of(2026, 1, 1, 14, 30),
                LocalDateTime.of(2026, 1, 1, 15, 0),
                LocalDateTime.of(2026, 1, 1, 17, 0),
                LocalDateTime.of(2026, 1, 2, 9, 0),
            ),
            slots.map { it.triggerAt }.toSet(),
        )
    }

    @Test
    fun `23시50분 저장 시 30분,1시간,3시간이 전부 07시로 밀리고 병합되어 2개`() {
        val now = LocalDateTime.of(2026, 1, 1, 23, 50)
        val slots = ReminderPlanner.plan(now, null)
        assertEquals(
            setOf(
                LocalDateTime.of(2026, 1, 2, 7, 0),
                LocalDateTime.of(2026, 1, 2, 9, 0),
            ),
            slots.map { it.triggerAt }.toSet(),
        )
        assertEquals(2, slots.size)
    }

    @Test
    fun `6시30분 저장 시 경계값 07시는 밀리지 않고 그대로`() {
        val now = LocalDateTime.of(2026, 1, 1, 6, 30)
        val slots = ReminderPlanner.plan(now, null)
        assertEquals(
            setOf(
                LocalDateTime.of(2026, 1, 1, 7, 0),
                LocalDateTime.of(2026, 1, 1, 7, 30),
                LocalDateTime.of(2026, 1, 1, 9, 30),
                LocalDateTime.of(2026, 1, 2, 9, 0),
            ),
            slots.map { it.triggerAt }.toSet(),
        )
    }

    // --- 돌아오는 아침 9시 (nextMorningNine) ---

    @Test
    fun `23시에 호출하면 다음날 9시`() {
        val from = LocalDateTime.of(2026, 1, 1, 23, 0)
        assertEquals(LocalDateTime.of(2026, 1, 2, 9, 0), ReminderPlanner.nextMorningNine(from))
    }

    @Test
    fun `1시에 호출하면 같은 날 9시`() {
        val from = LocalDateTime.of(2026, 1, 1, 1, 0)
        assertEquals(LocalDateTime.of(2026, 1, 1, 9, 0), ReminderPlanner.nextMorningNine(from))
    }

    @Test
    fun `9시 정각에 호출하면 경계값이라 다음날 9시`() {
        val from = LocalDateTime.of(2026, 1, 1, 9, 0)
        assertEquals(LocalDateTime.of(2026, 1, 2, 9, 0), ReminderPlanner.nextMorningNine(from))
    }

    // --- 스누즈 ---

    @Test
    fun `tomorrowMorningNine은 7시30분에 호출해도 다음날 9시`() {
        val from = LocalDateTime.of(2026, 1, 1, 7, 30)
        assertEquals(LocalDateTime.of(2026, 1, 2, 9, 0), ReminderPlanner.tomorrowMorningNine(from))
    }

    @Test
    fun `snoozeAt 23시55분에 10분 스누즈하면 다음날 0시5분, 방해금지 미적용`() {
        val now = LocalDateTime.of(2026, 1, 1, 23, 55)
        val result = ReminderPlanner.snoozeAt(now, SnoozeOption.MIN_10)
        assertEquals(LocalDateTime.of(2026, 1, 2, 0, 5), result)
    }
}
