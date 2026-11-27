package `in`.wizhy.wizhabit.domain.calculation

import `in`.wizhy.wizhabit.domain.model.DayStatus
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitLog
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

data class CalendarMonthCell(
    val date: LocalDate?,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isFuture: Boolean,
    val completedCount: Int,
    val scheduledCount: Int,
) {
    val hasCompletion: Boolean get() = completedCount > 0
    val isAllCompleted: Boolean get() = scheduledCount > 0 && completedCount >= scheduledCount
}

data class HeatmapDayCell(
    val date: LocalDate,
    val completedCount: Int,
    val intensityLevel: Int, // 0..4
    val isFuture: Boolean,
)

object CalendarHistoryCalculator {

    fun buildMonthGrid(
        yearMonth: YearMonth,
        selectedDate: LocalDate,
        today: LocalDate,
        habits: List<Habit>,
        schedulesByHabitId: Map<String, HabitSchedule>,
        logsByDate: Map<LocalDate, List<HabitLog>>,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): List<List<CalendarMonthCell>> {
        val firstOfMonth = yearMonth.atDay(1)
        val daysInMonth = yearMonth.lengthOfMonth()
        val leadingBlanks = (firstOfMonth.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
        val totalCells = leadingBlanks + daysInMonth
        val rows = (totalCells + 6) / 7

        val grid = mutableListOf<List<CalendarMonthCell>>()
        for (row in 0 until rows) {
            val rowCells = mutableListOf<CalendarMonthCell>()
            for (col in 0 until 7) {
                val cellIndex = row * 7 + col
                val dayNum = cellIndex - leadingBlanks + 1
                if (dayNum in 1..daysInMonth) {
                    val date = yearMonth.atDay(dayNum)
                    val dayLogs = logsByDate[date].orEmpty()
                    val completedHabitIds = dayLogs.filter { it.isCompleted }.map { it.habitId }.toSet()
                    val scheduledCount = countScheduledHabitsOnDate(
                        date = date,
                        habits = habits,
                        schedulesByHabitId = schedulesByHabitId,
                        loggedHabitIds = dayLogs.map { it.habitId }.toSet(),
                    )
                    rowCells.add(
                        CalendarMonthCell(
                            date = date,
                            isToday = date == today,
                            isSelected = date == selectedDate,
                            isFuture = date.isAfter(today),
                            completedCount = completedHabitIds.size,
                            scheduledCount = scheduledCount,
                        ),
                    )
                } else {
                    rowCells.add(
                        CalendarMonthCell(
                            date = null,
                            isToday = false,
                            isSelected = false,
                            isFuture = false,
                            completedCount = 0,
                            scheduledCount = 0,
                        ),
                    )
                }
            }
            grid.add(rowCells)
        }
        return grid
    }

    fun buildYearlyHeatmap(
        year: Int,
        today: LocalDate,
        completedCountByDate: Map<LocalDate, Int>,
        maxObservedCount: Int = 4,
    ): List<List<HeatmapDayCell>> {
        val jan1 = LocalDate.of(year, 1, 1)
        val dec31 = LocalDate.of(year, 12, 31)
        val gridStart = jan1.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val gridEnd = dec31.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

        val weeks = mutableListOf<List<HeatmapDayCell>>()
        var cursor = gridStart
        while (!cursor.isAfter(gridEnd)) {
            val weekCells = mutableListOf<HeatmapDayCell>()
            for (d in 0 until 7) {
                val count = if (cursor.year == year) completedCountByDate[cursor] ?: 0 else 0
                val level = computeIntensityLevel(count, maxObservedCount)
                weekCells.add(
                    HeatmapDayCell(
                        date = cursor,
                        completedCount = count,
                        intensityLevel = level,
                        isFuture = cursor.isAfter(today),
                    ),
                )
                cursor = cursor.plusDays(1)
            }
            weeks.add(weekCells)
        }
        return weeks
    }

    fun computeIntensityLevel(completedCount: Int, maxCount: Int): Int {
        if (completedCount <= 0) return 0
        val denom = maxCount.coerceAtLeast(4)
        val ratio = completedCount.toFloat() / denom.toFloat()
        return when {
            ratio <= 0.25f -> 1
            ratio <= 0.50f -> 2
            ratio <= 0.75f -> 3
            else -> 4
        }
    }

    fun countScheduledHabitsOnDate(
        date: LocalDate,
        habits: List<Habit>,
        schedulesByHabitId: Map<String, HabitSchedule>,
        loggedHabitIds: Set<String>,
    ): Int {
        return habits.count { habit ->
            if (habit.id in loggedHabitIds) return@count true
            if (habit.isArchived || habit.isPaused) return@count false
            val schedule = schedulesByHabitId[habit.id] ?: HabitSchedule(
                id = "default_${habit.id}",
                habitId = habit.id,
                startDate = habit.startDate,
                endDate = habit.endDate,
            )
            ScheduleEvaluator.isScheduledOn(schedule, date)
        }
    }

    fun isDateEditable(date: LocalDate, today: LocalDate): Boolean = !date.isAfter(today)

    fun evaluateStatusForDate(
        habit: Habit,
        schedule: HabitSchedule,
        date: LocalDate,
        today: LocalDate,
        isCompleted: Boolean,
    ): DayStatus = ScheduleEvaluator.evaluateDayStatus(schedule, date, today, isCompleted)
}
