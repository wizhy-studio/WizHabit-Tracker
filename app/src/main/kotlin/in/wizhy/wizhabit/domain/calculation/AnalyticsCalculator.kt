package `in`.wizhy.wizhabit.domain.calculation

import `in`.wizhy.wizhabit.domain.model.Category
import `in`.wizhy.wizhabit.domain.model.DailyGoalType
import `in`.wizhy.wizhabit.domain.model.GamificationConfig
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitLog
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.HabitStreakResult
import `in`.wizhy.wizhabit.domain.model.LevelProgress
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class StatsTimeframe(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly"),
}

data class TrendBar(
    val label: String,
    val completionRatio: Float,
    val completedCount: Int,
)

data class CategoryStat(
    val categoryName: String,
    val completedCount: Int,
    val scheduledCount: Int,
    val completionPercent: Int,
)

data class HabitAnalyticsItem(
    val habit: Habit,
    val categoryName: String,
    val streak: HabitStreakResult,
)

data class StatsDashboardData(
    val overallCompletionPercent: Int,
    val totalCompletions: Int,
    val currentDailyStreak: Int,
    val bestDailyStreak: Int,
    val totalXp: Int,
    val levelProgress: LevelProgress,
    val mostConsistentHabit: HabitAnalyticsItem?,
    val leastConsistentHabit: HabitAnalyticsItem?,
    val weeklyBars: List<TrendBar>,
    val monthlyBars: List<TrendBar>,
    val yearlyBars: List<TrendBar>,
    val categoryStats: List<CategoryStat>,
    val habitAnalytics: List<HabitAnalyticsItem>,
)

object AnalyticsCalculator {

    fun computeStats(
        today: LocalDate,
        habits: List<Habit>,
        categories: List<Category>,
        schedulesByHabitId: Map<String, HabitSchedule>,
        logs: List<HabitLog>,
        totalXp: Int,
        goalType: DailyGoalType = DailyGoalType.AT_LEAST_ONE,
        shieldProtectedDates: Set<LocalDate> = emptySet(),
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): StatsDashboardData {
        val categoriesById = categories.associateBy { it.id }
        val logsByHabitId = logs.groupBy { it.habitId }
        val logsByDate = logs.groupBy { it.date }

        val dailyStreak = StreakEngine.calculateDailyStreak(
            today = today,
            habits = habits,
            schedulesByHabitId = schedulesByHabitId,
            logs = logs,
            goalType = goalType,
            shieldProtectedDates = shieldProtectedDates,
        )

        val habitAnalytics = habits.filter { !it.isArchived }.map { habit ->
            val schedule = schedulesByHabitId[habit.id] ?: HabitSchedule(
                id = "default_${habit.id}",
                habitId = habit.id,
                startDate = habit.startDate,
                endDate = habit.endDate,
            )
            val streak = StreakEngine.calculateHabitStreak(
                habit = habit,
                schedule = schedule,
                logs = logsByHabitId[habit.id].orEmpty(),
                today = today,
                firstDayOfWeek = firstDayOfWeek,
            )
            HabitAnalyticsItem(
                habit = habit,
                categoryName = categoriesById[habit.categoryId]?.name ?: "General",
                streak = streak,
            )
        }

        val totalCompletions = logs.count { it.isCompleted }
        val overallPercent = if (habitAnalytics.isEmpty()) {
            0
        } else {
            habitAnalytics.map { it.streak.completionRatePercent }.average().toInt()
        }

        val withHistory = habitAnalytics.filter { it.streak.totalCompletions > 0 || !it.habit.startDate.isAfter(today) }
        val mostConsistent = withHistory.maxByOrNull { it.streak.completionRatePercent }
        val leastConsistent = if (withHistory.size > 1) {
            withHistory.minByOrNull { it.streak.completionRatePercent }
        } else {
            null
        }

        val weeklyBars = computeWeeklyBars(today, habits, schedulesByHabitId, logsByDate, firstDayOfWeek)
        val monthlyBars = computeMonthlyBars(today, habits, schedulesByHabitId, logsByDate)
        val yearlyBars = computeYearlyBars(today.year, habits, schedulesByHabitId, logsByDate)

        val categoryStats = habitAnalytics
            .groupBy { it.categoryName }
            .map { (catName, items) ->
                val completed = items.sumOf { it.streak.totalCompletions }
                val avgRate = items.map { it.streak.completionRatePercent }.average().toInt()
                CategoryStat(
                    categoryName = catName,
                    completedCount = completed,
                    scheduledCount = items.size,
                    completionPercent = avgRate,
                )
            }
            .sortedByDescending { it.completionPercent }

        return StatsDashboardData(
            overallCompletionPercent = overallPercent,
            totalCompletions = totalCompletions,
            currentDailyStreak = dailyStreak.currentStreak,
            bestDailyStreak = dailyStreak.bestStreak,
            totalXp = totalXp,
            levelProgress = GamificationConfig.calculateLevel(totalXp),
            mostConsistentHabit = mostConsistent,
            leastConsistentHabit = leastConsistent,
            weeklyBars = weeklyBars,
            monthlyBars = monthlyBars,
            yearlyBars = yearlyBars,
            categoryStats = categoryStats,
            habitAnalytics = habitAnalytics,
        )
    }

    private fun computeWeeklyBars(
        today: LocalDate,
        habits: List<Habit>,
        schedulesByHabitId: Map<String, HabitSchedule>,
        logsByDate: Map<LocalDate, List<HabitLog>>,
        firstDayOfWeek: DayOfWeek,
    ): List<TrendBar> {
        val weekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        return (0..6).map { offset ->
            val date = weekStart.plusDays(offset.toLong())
            val dayLogs = logsByDate[date].orEmpty()
            val completed = dayLogs.count { it.isCompleted }
            val scheduled = CalendarHistoryCalculator.countScheduledHabitsOnDate(
                date = date,
                habits = habits,
                schedulesByHabitId = schedulesByHabitId,
                loggedHabitIds = dayLogs.map { it.habitId }.toSet(),
            )
            val ratio = if (scheduled == 0) 0f else (completed.toFloat() / scheduled.toFloat()).coerceIn(0f, 1f)
            TrendBar(
                label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                completionRatio = ratio,
                completedCount = completed,
            )
        }
    }

    private fun computeMonthlyBars(
        today: LocalDate,
        habits: List<Habit>,
        schedulesByHabitId: Map<String, HabitSchedule>,
        logsByDate: Map<LocalDate, List<HabitLog>>,
    ): List<TrendBar> {
        val ym = YearMonth.from(today)
        val totalDays = ym.lengthOfMonth()
        val ranges = listOf(1..7, 8..14, 15..21, 22..totalDays)
        return ranges.mapIndexed { idx, range ->
            var completed = 0
            var scheduled = 0
            range.forEach { day ->
                val date = ym.atDay(day)
                if (!date.isAfter(today)) {
                    val dayLogs = logsByDate[date].orEmpty()
                    completed += dayLogs.count { it.isCompleted }
                    scheduled += CalendarHistoryCalculator.countScheduledHabitsOnDate(
                        date = date,
                        habits = habits,
                        schedulesByHabitId = schedulesByHabitId,
                        loggedHabitIds = dayLogs.map { it.habitId }.toSet(),
                    )
                }
            }
            val ratio = if (scheduled == 0) 0f else (completed.toFloat() / scheduled.toFloat()).coerceIn(0f, 1f)
            TrendBar(label = "W${idx + 1}", completionRatio = ratio, completedCount = completed)
        }
    }

    private fun computeYearlyBars(
        year: Int,
        habits: List<Habit>,
        schedulesByHabitId: Map<String, HabitSchedule>,
        logsByDate: Map<LocalDate, List<HabitLog>>,
    ): List<TrendBar> {
        return (1..12).map { month ->
            val ym = YearMonth.of(year, month)
            var completed = 0
            var scheduled = 0
            for (day in 1..ym.lengthOfMonth()) {
                val date = ym.atDay(day)
                val dayLogs = logsByDate[date].orEmpty()
                completed += dayLogs.count { it.isCompleted }
                if (dayLogs.isNotEmpty()) {
                    scheduled += CalendarHistoryCalculator.countScheduledHabitsOnDate(
                        date = date,
                        habits = habits,
                        schedulesByHabitId = schedulesByHabitId,
                        loggedHabitIds = dayLogs.map { it.habitId }.toSet(),
                    )
                }
            }
            val ratio = if (scheduled == 0) 0f else (completed.toFloat() / scheduled.toFloat()).coerceIn(0f, 1f)
            TrendBar(
                label = ym.month.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                completionRatio = ratio,
                completedCount = completed,
            )
        }
    }
}
