package `in`.wizhy.wizhabit.domain.calculation

import `in`.wizhy.wizhabit.domain.model.DayStatus
import `in`.wizhy.wizhabit.domain.model.HabitReminder
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class ScheduleEvaluatorTest {

    private val start = LocalDate.of(2026, 11, 23) // Monday

    @Test
    fun weekdaysSchedule_matchesOnlySelectedDaysWithinWindow() {
        val mask = HabitSchedule.maskForDays(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY))
        val schedule = HabitSchedule(
            id = "s1",
            habitId = "h1",
            scheduleType = ScheduleType.WEEKDAYS,
            daysOfWeekMask = mask,
            startDate = start,
            endDate = start.plusDays(6),
        )

        assertTrue(ScheduleEvaluator.isScheduledOn(schedule, start)) // Mon
        assertFalse(ScheduleEvaluator.isScheduledOn(schedule, start.plusDays(1))) // Tue
        assertTrue(ScheduleEvaluator.isScheduledOn(schedule, start.plusDays(2))) // Wed
        assertFalse(ScheduleEvaluator.isScheduledOn(schedule, start.plusDays(7))) // Past endDate
    }

    @Test
    fun everyNDays_evaluatesIntervalFromStartDate() {
        val schedule = HabitSchedule(
            id = "s2",
            habitId = "h2",
            scheduleType = ScheduleType.EVERY_N_DAYS,
            intervalDays = 3,
            startDate = start,
        )

        assertTrue(ScheduleEvaluator.isScheduledOn(schedule, start))
        assertFalse(ScheduleEvaluator.isScheduledOn(schedule, start.plusDays(1)))
        assertFalse(ScheduleEvaluator.isScheduledOn(schedule, start.plusDays(2)))
        assertTrue(ScheduleEvaluator.isScheduledOn(schedule, start.plusDays(3)))
    }

    @Test
    fun dayStatus_distinguishesCompletedScheduledMissedRestAndFuture() {
        val mask = HabitSchedule.maskForDays(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
        val schedule = HabitSchedule(
            id = "s3",
            habitId = "h3",
            scheduleType = ScheduleType.WEEKDAYS,
            daysOfWeekMask = mask,
            startDate = start,
        )
        val today = start.plusDays(2) // Wednesday

        assertEquals(DayStatus.COMPLETED, ScheduleEvaluator.evaluateDayStatus(schedule, start, today, isCompleted = true))
        assertEquals(DayStatus.REST_DAY, ScheduleEvaluator.evaluateDayStatus(schedule, start.plusDays(1), today, isCompleted = false))
        assertEquals(DayStatus.SCHEDULED, ScheduleEvaluator.evaluateDayStatus(schedule, today, today, isCompleted = false))
        assertEquals(DayStatus.FUTURE, ScheduleEvaluator.evaluateDayStatus(schedule, today.plusDays(1), today, isCompleted = false))

        val missedMonday = ScheduleEvaluator.evaluateDayStatus(schedule, start, today, isCompleted = false)
        assertEquals(DayStatus.MISSED, missedMonday)
    }

    @Test
    fun periodProgress_countsCompletionsWithinWeekAndMonth() {
        val weekly = HabitSchedule(
            id = "s4",
            habitId = "h4",
            scheduleType = ScheduleType.TIMES_PER_WEEK,
            targetCount = 3,
            startDate = start,
        )
        val completed = setOf(start, start.plusDays(2), start.plusDays(8)) // 2 in first week, 1 in second week
        val progress = ScheduleEvaluator.evaluatePeriodProgress(weekly, start.plusDays(4), completed)
        assertNotNull(progress)
        assertEquals(2, progress!!.completedCount)
        assertEquals(3, progress.targetCount)
        assertFalse(progress.isTargetMet)
    }

    @Test
    fun nextReminderTrigger_respectsEnabledDaysAndTimezone() {
        val zone = ZoneId.of("Asia/Kolkata")
        val now = ZonedDateTime.of(2026, 11, 27, 20, 0, 0, 0, zone) // Friday 8:00 PM
        val reminder = HabitReminder(
            id = "r1",
            habitId = "h1",
            isEnabled = true,
            hour = 7,
            minute = 30,
            daysOfWeekMask = HabitSchedule.maskForDays(setOf(DayOfWeek.SATURDAY)),
            message = "Morning routine",
        )

        val next = ScheduleEvaluator.nextReminderTrigger(reminder, now)
        assertNotNull(next)
        assertEquals(LocalDate.of(2026, 11, 28), next!!.toLocalDate())
        assertEquals(7, next.hour)
        assertEquals(30, next.minute)

        val disabled = reminder.copy(isEnabled = false)
        assertNull(ScheduleEvaluator.nextReminderTrigger(disabled, now))
    }
}
