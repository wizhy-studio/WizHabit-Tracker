package `in`.wizhy.wizhabit.data.repository

import `in`.wizhy.wizhabit.domain.calculation.CalendarMonthCell
import `in`.wizhy.wizhabit.domain.calculation.HeatmapDayCell
import `in`.wizhy.wizhabit.domain.model.Category
import `in`.wizhy.wizhabit.domain.model.DayStatus
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitLog
import java.time.LocalDate
import java.time.YearMonth

data class CalendarDayHabitItem(
    val habit: Habit,
    val category: Category?,
    val log: HabitLog?,
    val status: DayStatus,
) {
    val isCompleted: Boolean get() = log?.isCompleted == true
    val currentProgress: Double get() = log?.progressValue ?: 0.0
}

data class CalendarScreenData(
    val yearMonth: YearMonth,
    val selectedDate: LocalDate,
    val today: LocalDate,
    val isEditable: Boolean,
    val selectedDateXp: Int,
    val monthGrid: List<List<CalendarMonthCell>>,
    val yearlyHeatmap: List<List<HeatmapDayCell>>,
    val yearTotalCompletions: Int,
    val selectedDayHabits: List<CalendarDayHabitItem>,
)
