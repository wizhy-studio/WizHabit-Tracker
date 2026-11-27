package `in`.wizhy.wizhabit.domain.calculation

import `in`.wizhy.wizhabit.domain.model.DayStatus
import `in`.wizhy.wizhabit.domain.model.HabitReminder
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.PeriodProgress
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

object ScheduleEvaluator {

    fun isWithinActiveWindow(schedule: HabitSchedule, date: LocalDate): Boolean {
        if (date.isBefore(schedule.startDate)) return false
        val end = schedule.endDate
        if (end != null && date.isAfter(end)) return false
        return true
    }

    fun isScheduledOn(schedule: HabitSchedule, date: LocalDate): Boolean {
        if (!isWithinActiveWindow(schedule, date)) return false
        return when (schedule.scheduleType) {
            ScheduleType.DAILY -> true
            ScheduleType.WEEKDAYS -> isDayInMask(schedule.daysOfWeekMask, date.dayOfWeek)
            ScheduleType.CUSTOM -> isDayInMask(schedule.daysOfWeekMask, date.dayOfWeek)
            ScheduleType.EVERY_N_DAYS -> {
                val interval = schedule.intervalDays.coerceAtLeast(1).toLong()
                val daysBetween = ChronoUnit.DAYS.between(schedule.startDate, date)
                daysBetween >= 0L && (daysBetween % interval == 0L)
            }
            ScheduleType.TIMES_PER_WEEK,
            ScheduleType.TIMES_PER_MONTH,
            -> true
        }
    }

    fun evaluateDayStatus(
        schedule: HabitSchedule,
        date: LocalDate,
        today: LocalDate,
        isCompleted: Boolean,
    ): DayStatus {
        if (date.isAfter(today)) return DayStatus.FUTURE
        if (isCompleted) return DayStatus.COMPLETED
        if (!isScheduledOn(schedule, date)) return DayStatus.REST_DAY
        return if (date.isBefore(today)) DayStatus.MISSED else DayStatus.SCHEDULED
    }

    fun evaluatePeriodProgress(
        schedule: HabitSchedule,
        referenceDate: LocalDate,
        completedDates: Set<LocalDate>,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): PeriodProgress? {
        return when (schedule.scheduleType) {
            ScheduleType.TIMES_PER_WEEK -> {
                val weekStart = referenceDate.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
                val weekEnd = weekStart.plusDays(6)
                val count = completedDates.count { !it.isBefore(weekStart) && !it.isAfter(weekEnd) }
                PeriodProgress(
                    completedCount = count,
                    targetCount = schedule.targetCount.coerceAtLeast(1),
                    periodLabel = "this week",
                )
            }
            ScheduleType.TIMES_PER_MONTH -> {
                val ym = YearMonth.from(referenceDate)
                val monthStart = ym.atDay(1)
                val monthEnd = ym.atEndOfMonth()
                val count = completedDates.count { !it.isBefore(monthStart) && !it.isAfter(monthEnd) }
                PeriodProgress(
                    completedCount = count,
                    targetCount = schedule.targetCount.coerceAtLeast(1),
                    periodLabel = "this month",
                )
            }
            else -> null
        }
    }

    fun nextReminderTrigger(
        reminder: HabitReminder,
        now: ZonedDateTime,
    ): ZonedDateTime? {
        if (!reminder.isEnabled || reminder.daysOfWeekMask == 0) return null
        val triggerTime = LocalTime.of(
            reminder.hour.coerceIn(0, 23),
            reminder.minute.coerceIn(0, 59),
        )
        for (offset in 0L..7L) {
            val candidateDate = now.toLocalDate().plusDays(offset)
            if (!isDayInMask(reminder.daysOfWeekMask, candidateDate.dayOfWeek)) continue
            val candidate = ZonedDateTime.of(candidateDate, triggerTime, now.zone)
            if (candidate.isAfter(now)) {
                return candidate
            }
        }
        return null
    }

    fun isDayInMask(mask: Int, dayOfWeek: DayOfWeek): Boolean {
        val bit = 1 shl (dayOfWeek.value - 1)
        return (mask and bit) != 0
    }
}
