package `in`.wizhy.wizhabit.domain.calculation

import `in`.wizhy.wizhabit.domain.model.DailyGoalType
import `in`.wizhy.wizhabit.domain.model.GamificationConfig
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitLog
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import `in`.wizhy.wizhabit.domain.model.TrackingType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class StreakEngineTest {

    private fun habit(
        id: String = "h1",
        startDate: LocalDate,
    ) = Habit(
        id = id,
        name = "Habit $id",
        description = "",
        categoryId = "cat_health",
        iconKey = "check",
        colorHex = 0xFF3B6E52L,
        trackingType = TrackingType.BINARY,
        targetValue = 1.0,
        unit = "",
        incrementValue = 1.0,
        startDate = startDate,
        endDate = null,
        isArchived = false,
        isPaused = false,
        sortOrder = 0,
        createdAtEpochMs = 0L,
        archivedAtEpochMs = null,
    )

    private fun log(habitId: String, date: LocalDate, completed: Boolean = true) = HabitLog(
        id = "log_${habitId}_$date",
        habitId = habitId,
        date = date,
        isCompleted = completed,
        progressValue = if (completed) 1.0 else 0.0,
        targetSnapshot = 1.0,
        trackingTypeSnapshot = TrackingType.BINARY,
        completedAtEpochMs = 0L,
        note = null,
    )

    @Test
    fun dailyStreak_firstCompletionAndConsecutiveDays() {
        val start = LocalDate.of(2026, 11, 25)
        val h = habit(startDate = start)
        val logs = listOf(
            log("h1", start),
            log("h1", start.plusDays(1)),
            log("h1", start.plusDays(2)),
        )

        val result = StreakEngine.calculateDailyStreak(
            today = start.plusDays(2),
            habits = listOf(h),
            schedulesByHabitId = emptyMap(),
            logs = logs,
        )

        assertEquals(3, result.currentStreak)
        assertEquals(3, result.bestStreak)
        assertTrue(result.isTodayQualified)
    }

    @Test
    fun dailyStreak_restDaysAreNeutralAndDoNotBreakStreak() {
        val mon = LocalDate.of(2026, 11, 23)
        val h = habit(startDate = mon)
        val schedule = HabitSchedule(
            id = "s1",
            habitId = "h1",
            scheduleType = ScheduleType.WEEKDAYS,
            daysOfWeekMask = HabitSchedule.maskForDays(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)),
            startDate = mon,
        )
        // Tuesday is a rest day; Mon & Wed completed
        val logs = listOf(log("h1", mon), log("h1", mon.plusDays(2)))
        val result = StreakEngine.calculateDailyStreak(
            today = mon.plusDays(2),
            habits = listOf(h),
            schedulesByHabitId = mapOf("h1" to schedule),
            logs = logs,
        )

        assertEquals(2, result.currentStreak)
        assertEquals(2, result.bestStreak)
    }

    @Test
    fun dailyStreak_missedEligibleDayBreaksUnlessShieldProtected() {
        val start = LocalDate.of(2026, 11, 20)
        val h = habit(startDate = start)
        val missedDay = start.plusDays(2)
        val logs = listOf(
            log("h1", start),
            log("h1", start.plusDays(1)),
            // start + 2 missed
            log("h1", start.plusDays(3)),
        )

        val withoutShield = StreakEngine.calculateDailyStreak(
            today = start.plusDays(3),
            habits = listOf(h),
            schedulesByHabitId = emptyMap(),
            logs = logs,
        )
        assertEquals(1, withoutShield.currentStreak)
        assertEquals(2, withoutShield.bestStreak)

        val withShield = StreakEngine.calculateDailyStreak(
            today = start.plusDays(3),
            habits = listOf(h),
            schedulesByHabitId = emptyMap(),
            logs = logs,
            shieldProtectedDates = setOf(missedDay),
        )
        assertEquals(3, withShield.currentStreak)
        assertTrue(missedDay in withShield.shieldProtectedDates)
    }

    @Test
    fun findLatestMissedEligibleDate_neverTargetsRestDay() {
        val mon = LocalDate.of(2026, 11, 23)
        val tue = mon.plusDays(1)
        val wed = mon.plusDays(2)
        val h = habit(startDate = mon)
        val schedule = HabitSchedule(
            id = "s1",
            habitId = "h1",
            scheduleType = ScheduleType.WEEKDAYS,
            daysOfWeekMask = HabitSchedule.maskForDays(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)),
            startDate = mon,
        )
        val missedOnRestDay = StreakEngine.findLatestMissedEligibleDate(
            today = wed, // yesterday is Tuesday (rest day)
            habits = listOf(h),
            schedulesByHabitId = mapOf("h1" to schedule),
            logs = listOf(log("h1", mon)),
            goalType = DailyGoalType.AT_LEAST_ONE,
            alreadyProtectedDates = emptySet(),
        )
        assertNull(missedOnRestDay)

        val missedOnEligibleDay = StreakEngine.findLatestMissedEligibleDate(
            today = tue, // yesterday is Monday (eligible)
            habits = listOf(h),
            schedulesByHabitId = mapOf("h1" to schedule),
            logs = emptyList(),
            goalType = DailyGoalType.AT_LEAST_ONE,
            alreadyProtectedDates = emptySet(),
        )
        assertNotNull(missedOnEligibleDay)
        assertEquals(mon, missedOnEligibleDay)
    }

    @Test
    fun individualHabitStreak_weeklyTargetEvaluatesCalendarWeeks() {
        val mon = LocalDate.of(2026, 11, 16)
        val h = habit(startDate = mon)
        val schedule = HabitSchedule(
            id = "s_w",
            habitId = "h1",
            scheduleType = ScheduleType.TIMES_PER_WEEK,
            targetCount = 2,
            startDate = mon,
        )
        val logs = listOf(
            log("h1", mon),
            log("h1", mon.plusDays(3)),
            log("h1", mon.plusWeeks(1)),
            log("h1", mon.plusWeeks(1).plusDays(2)),
        )
        val result = StreakEngine.calculateHabitStreak(
            habit = h,
            schedule = schedule,
            logs = logs,
            today = mon.plusWeeks(1).plusDays(4),
        )
        assertEquals(2, result.currentStreak)
        assertEquals(2, result.bestStreak)
        assertEquals(100, result.completionRatePercent)
    }

    @Test
    fun levelCalculation_progressesCleanly() {
        val lvl1 = GamificationConfig.calculateLevel(0)
        assertEquals(1, lvl1.level)
        assertEquals(0, lvl1.xpIntoCurrentLevel)

        val lvl2 = GamificationConfig.calculateLevel(275)
        assertEquals(2, lvl2.level)
        assertEquals(25, lvl2.xpIntoCurrentLevel)
        assertFalse(lvl2.progressRatio == 0f)
    }
}
