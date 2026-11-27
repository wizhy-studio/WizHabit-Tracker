package `in`.wizhy.wizhabit.domain.model

import java.time.DayOfWeek
import java.time.LocalDate

enum class ScheduleType(val label: String) {
    DAILY("Every day"),
    WEEKDAYS("Selected weekdays"),
    TIMES_PER_WEEK("X times per week"),
    TIMES_PER_MONTH("X times per month"),
    EVERY_N_DAYS("Every N days"),
    CUSTOM("Custom schedule"),
}

enum class DayStatus {
    COMPLETED,
    SCHEDULED,
    MISSED,
    REST_DAY,
    FUTURE,
}

data class HabitSchedule(
    val id: String,
    val habitId: String,
    val scheduleType: ScheduleType = ScheduleType.DAILY,
    val daysOfWeekMask: Int = ALL_DAYS_MASK,
    val targetCount: Int = 3,
    val intervalDays: Int = 2,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
) {
    companion object {
        const val ALL_DAYS_MASK = 0b1111111 // Mon..Sun

        fun maskForDays(days: Set<DayOfWeek>): Int {
            var mask = 0
            days.forEach { day ->
                mask = mask or (1 shl (day.value - 1))
            }
            return mask
        }

        fun daysFromMask(mask: Int): Set<DayOfWeek> =
            DayOfWeek.entries.filterTo(mutableSetOf()) { day ->
                (mask and (1 shl (day.value - 1))) != 0
            }
    }
}

data class PeriodProgress(
    val completedCount: Int,
    val targetCount: Int,
    val periodLabel: String,
) {
    val isTargetMet: Boolean get() = completedCount >= targetCount
}

data class HabitReminder(
    val id: String,
    val habitId: String,
    val isEnabled: Boolean,
    val hour: Int,
    val minute: Int,
    val daysOfWeekMask: Int = HabitSchedule.ALL_DAYS_MASK,
    val message: String = "",
)
