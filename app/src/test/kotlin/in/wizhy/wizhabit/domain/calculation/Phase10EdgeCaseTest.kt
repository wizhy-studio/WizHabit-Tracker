package `in`.wizhy.wizhabit.domain.calculation

import `in`.wizhy.wizhabit.domain.model.DailyGoalType
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitLog
import `in`.wizhy.wizhabit.domain.model.HabitReminder
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import `in`.wizhy.wizhabit.domain.model.TrackingType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class Phase10EdgeCaseTest {

    @Test
    fun streakEngine_handlesEmptyDatasetsSafely() {
        val today = LocalDate.of(2026, 11, 28)
        val result = StreakEngine.calculateDailyStreak(
            today = today,
            habits = emptyList(),
            schedulesByHabitId = emptyMap(),
            logs = emptyList(),
        )
        assertEquals(0, result.currentStreak)
        assertEquals(0, result.bestStreak)
        assertFalse(result.isTodayQualified)
    }

    @Test
    fun streakEngine_handlesYearBoundaryAndLeapYearConsecutively() {
        val start = LocalDate.of(2024, 2, 28) // 2024 is leap year
        val leapDay = LocalDate.of(2024, 2, 29)
        val mar1 = LocalDate.of(2024, 3, 1)
        val habit = Habit(
            id = "h_leap",
            name = "Leap Habit",
            description = "",
            categoryId = "cat_health",
            iconKey = "check",
            colorHex = 0xFF3B6E52L,
            trackingType = TrackingType.BINARY,
            targetValue = 1.0,
            unit = "",
            incrementValue = 1.0,
            startDate = start,
            endDate = null,
            isArchived = false,
            isPaused = false,
            sortOrder = 0,
            createdAtEpochMs = 0L,
            archivedAtEpochMs = null,
        )
        val logs = listOf(start, leapDay, mar1).map { d ->
            HabitLog("l_$d", "h_leap", d, true, 1.0, 1.0, TrackingType.BINARY, 0L, null)
        }
        val result = StreakEngine.calculateDailyStreak(
            today = mar1,
            habits = listOf(habit),
            schedulesByHabitId = emptyMap(),
            logs = logs,
        )
        assertEquals(3, result.currentStreak)
        assertEquals(3, result.bestStreak)
    }

    @Test
    fun streakEngine_handlesDecemberToJanuaryYearBoundary() {
        val dec30 = LocalDate.of(2025, 12, 30)
        val dec31 = LocalDate.of(2025, 12, 31)
        val jan1 = LocalDate.of(2026, 1, 1)
        val habit = Habit(
            id = "h_year",
            name = "Year Habit",
            description = "",
            categoryId = "cat_health",
            iconKey = "check",
            colorHex = 0xFF3B6E52L,
            trackingType = TrackingType.BINARY,
            targetValue = 1.0,
            unit = "",
            incrementValue = 1.0,
            startDate = dec30,
            endDate = null,
            isArchived = false,
            isPaused = false,
            sortOrder = 0,
            createdAtEpochMs = 0L,
            archivedAtEpochMs = null,
        )
        val logs = listOf(dec30, dec31, jan1).map { d ->
            HabitLog("l_$d", "h_year", d, true, 1.0, 1.0, TrackingType.BINARY, 0L, null)
        }
        val result = StreakEngine.calculateDailyStreak(
            today = jan1,
            habits = listOf(habit),
            schedulesByHabitId = emptyMap(),
            logs = logs,
        )
        assertEquals(3, result.currentStreak)
        assertEquals(3, result.bestStreak)
    }

    @Test
    fun dailyGoalTypes_enforceThresholdsAccurately() {
        assertFalse(StreakEngine.isDayGoalMet(0, 4, DailyGoalType.AT_LEAST_ONE))
        assertTrue(StreakEngine.isDayGoalMet(1, 4, DailyGoalType.AT_LEAST_ONE))
        assertFalse(StreakEngine.isDayGoalMet(1, 4, DailyGoalType.PERCENT_50))
        assertTrue(StreakEngine.isDayGoalMet(2, 4, DailyGoalType.PERCENT_50))
        assertFalse(StreakEngine.isDayGoalMet(2, 4, DailyGoalType.PERCENT_75))
        assertTrue(StreakEngine.isDayGoalMet(3, 4, DailyGoalType.PERCENT_75))
        assertFalse(StreakEngine.isDayGoalMet(3, 4, DailyGoalType.ALL_SCHEDULED))
        assertTrue(StreakEngine.isDayGoalMet(4, 4, DailyGoalType.ALL_SCHEDULED))
    }

    @Test
    fun reminderTrigger_handlesDstSpringForwardTransition() {
        // US Eastern spring-forward 2026-03-08 02:00 -> 03:00
        val zone = ZoneId.of("America/New_York")
        val beforeDst = ZonedDateTime.of(2026, 3, 7, 23, 0, 0, 0, zone)
        val reminder = HabitReminder(
            id = "r_dst",
            habitId = "h1",
            isEnabled = true,
            hour = 8,
            minute = 0,
            daysOfWeekMask = HabitSchedule.ALL_DAYS_MASK,
        )
        val next = ScheduleEvaluator.nextReminderTrigger(reminder, beforeDst)
        assertNotNull(next)
        assertEquals(LocalDate.of(2026, 3, 8), next!!.toLocalDate())
        assertEquals(8, next.hour)
    }
}
