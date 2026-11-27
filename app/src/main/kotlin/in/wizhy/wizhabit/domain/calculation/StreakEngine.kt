package `in`.wizhy.wizhabit.domain.calculation

import `in`.wizhy.wizhabit.domain.model.DailyGoalType
import `in`.wizhy.wizhabit.domain.model.DailyStreakResult
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitLog
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.HabitStreakResult
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import kotlin.math.ceil

object StreakEngine {

    fun isDayGoalMet(
        completedCount: Int,
        scheduledCount: Int,
        goalType: DailyGoalType,
    ): Boolean {
        if (scheduledCount <= 0 || completedCount <= 0) return false
        return when (goalType) {
            DailyGoalType.AT_LEAST_ONE -> completedCount >= 1
            DailyGoalType.PERCENT_50 -> completedCount >= ceil(scheduledCount * 0.5).toInt()
            DailyGoalType.PERCENT_75 -> completedCount >= ceil(scheduledCount * 0.75).toInt()
            DailyGoalType.ALL_SCHEDULED -> completedCount >= scheduledCount
        }
    }

    fun calculateDailyStreak(
        today: LocalDate,
        habits: List<Habit>,
        schedulesByHabitId: Map<String, HabitSchedule>,
        logs: List<HabitLog>,
        goalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
        shieldProtectedDates: Set<LocalDate> = emptySet(),
    ): DailyStreakResult {
        if (habits.isEmpty() && logs.isEmpty()) {
            return DailyStreakResult(0, 0, emptySet(), emptySet(), false)
        }

        val earliestHabitDate = habits.minOfOrNull { it.startDate }
        val earliestLogDate = logs.minOfOrNull { it.date }
        val startDate = listOfNotNull(earliestHabitDate, earliestLogDate).minOrNull() ?: today
        if (startDate.isAfter(today)) {
            return DailyStreakResult(0, 0, emptySet(), emptySet(), false)
        }

        val logsByDate = logs.groupBy { it.date }
        val qualifiedDates = mutableSetOf<LocalDate>()
        val usedShieldDates = mutableSetOf<LocalDate>()

        var runningStreak = 0
        var bestStreak = 0
        var cursor = startDate

        while (!cursor.isAfter(today)) {
            val dayLogs = logsByDate[cursor].orEmpty()
            val completedCount = dayLogs.count { it.isCompleted }
            val scheduledCount = CalendarHistoryCalculator.countScheduledHabitsOnDate(
                date = cursor,
                habits = habits,
                schedulesByHabitId = schedulesByHabitId,
                loggedHabitIds = dayLogs.map { it.habitId }.toSet(),
            )

            if (scheduledCount == 0) {
                // Rest day: neutral, neither breaks nor increments streak
                cursor = cursor.plusDays(1)
                continue
            }

            val goalMet = isDayGoalMet(completedCount, scheduledCount, goalType)
            if (goalMet) {
                qualifiedDates.add(cursor)
                runningStreak += 1
                if (runningStreak > bestStreak) bestStreak = runningStreak
            } else if (cursor in shieldProtectedDates && cursor.isBefore(today)) {
                // Protected missed eligible day preserves streak without inflating it
                usedShieldDates.add(cursor)
            } else if (cursor.isBefore(today)) {
                runningStreak = 0
            }
            cursor = cursor.plusDays(1)
        }

        // If today is eligible and not yet completed, currentStreak still reflects yesterday's active streak
        val currentStreak = runningStreak
        return DailyStreakResult(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            qualifiedDates = qualifiedDates,
            shieldProtectedDates = usedShieldDates,
            isTodayQualified = today in qualifiedDates,
        )
    }

    fun calculateHabitStreak(
        habit: Habit,
        schedule: HabitSchedule,
        logs: List<HabitLog>,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): HabitStreakResult {
        val completedDates = logs.filter { it.isCompleted }.map { it.date }.toSet()
        val totalCompletions = completedDates.size

        if (schedule.scheduleType == ScheduleType.TIMES_PER_WEEK) {
            return calculatePeriodHabitStreak(
                habit = habit,
                targetPerPeriod = schedule.targetCount.coerceAtLeast(1),
                completedDates = completedDates,
                today = today,
                isWeekly = true,
                firstDayOfWeek = firstDayOfWeek,
            )
        }
        if (schedule.scheduleType == ScheduleType.TIMES_PER_MONTH) {
            return calculatePeriodHabitStreak(
                habit = habit,
                targetPerPeriod = schedule.targetCount.coerceAtLeast(1),
                completedDates = completedDates,
                today = today,
                isWeekly = false,
                firstDayOfWeek = firstDayOfWeek,
            )
        }

        val start = habit.startDate
        if (start.isAfter(today)) {
            return HabitStreakResult(0, 0, totalCompletions, 0)
        }

        var running = 0
        var best = 0
        var scheduledDaysCount = 0
        var completedScheduledCount = 0

        var cursor = start
        val endLimit = habit.endDate?.let { minOf(it, today) } ?: today
        while (!cursor.isAfter(endLimit)) {
            val isScheduled = ScheduleEvaluator.isScheduledOn(schedule, cursor)
            if (isScheduled) {
                scheduledDaysCount += 1
                if (cursor in completedDates) {
                    completedScheduledCount += 1
                    running += 1
                    if (running > best) best = running
                } else if (cursor.isBefore(today)) {
                    running = 0
                }
            }
            cursor = cursor.plusDays(1)
        }

        val rate = if (scheduledDaysCount == 0) 0 else ((completedScheduledCount * 100f) / scheduledDaysCount).toInt().coerceIn(0, 100)
        return HabitStreakResult(
            currentStreak = running,
            bestStreak = best,
            totalCompletions = totalCompletions,
            completionRatePercent = rate,
        )
    }

    private fun calculatePeriodHabitStreak(
        habit: Habit,
        targetPerPeriod: Int,
        completedDates: Set<LocalDate>,
        today: LocalDate,
        isWeekly: Boolean,
        firstDayOfWeek: DayOfWeek,
    ): HabitStreakResult {
        val totalCompletions = completedDates.size
        if (habit.startDate.isAfter(today)) {
            return HabitStreakResult(0, 0, totalCompletions, 0)
        }

        var running = 0
        var best = 0
        var totalPeriods = 0
        var metPeriods = 0

        if (isWeekly) {
            var periodStart = habit.startDate.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
            val currentPeriodStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
            while (!periodStart.isAfter(currentPeriodStart)) {
                val periodEnd = periodStart.plusDays(6)
                val count = completedDates.count { !it.isBefore(periodStart) && !it.isAfter(periodEnd) }
                totalPeriods += 1
                if (count >= targetPerPeriod) {
                    metPeriods += 1
                    running += 1
                    if (running > best) best = running
                } else if (periodStart.isBefore(currentPeriodStart)) {
                    running = 0
                }
                periodStart = periodStart.plusWeeks(1)
            }
        } else {
            var ym = YearMonth.from(habit.startDate)
            val currentYm = YearMonth.from(today)
            while (!ym.isAfter(currentYm)) {
                val count = completedDates.count { YearMonth.from(it) == ym }
                totalPeriods += 1
                if (count >= targetPerPeriod) {
                    metPeriods += 1
                    running += 1
                    if (running > best) best = running
                } else if (ym.isBefore(currentYm)) {
                    running = 0
                }
                ym = ym.plusMonths(1)
            }
        }

        val rate = if (totalPeriods == 0) 0 else ((metPeriods * 100f) / totalPeriods).toInt().coerceIn(0, 100)
        return HabitStreakResult(
            currentStreak = running,
            bestStreak = best,
            totalCompletions = totalCompletions,
            completionRatePercent = rate,
        )
    }

    fun findLatestMissedEligibleDate(
        today: LocalDate,
        habits: List<Habit>,
        schedulesByHabitId: Map<String, HabitSchedule>,
        logs: List<HabitLog>,
        goalType: DailyGoalType,
        alreadyProtectedDates: Set<LocalDate>,
    ): LocalDate? {
        val yesterday = today.minusDays(1)
        if (yesterday in alreadyProtectedDates) return null
        val logsByDate = logs.groupBy { it.date }
        val dayLogs = logsByDate[yesterday].orEmpty()
        val scheduledCount = CalendarHistoryCalculator.countScheduledHabitsOnDate(
            date = yesterday,
            habits = habits,
            schedulesByHabitId = schedulesByHabitId,
            loggedHabitIds = dayLogs.map { it.habitId }.toSet(),
        )
        if (scheduledCount == 0) return null // Rest day: never consume a shield
        val completedCount = dayLogs.count { it.isCompleted }
        return if (!isDayGoalMet(completedCount, scheduledCount, goalType)) yesterday else null
    }
}
