package `in`.wizhy.wizhabit.core.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import `in`.wizhy.wizhabit.WizHabitApplication
import `in`.wizhy.wizhabit.domain.calculation.ScheduleEvaluator
import `in`.wizhy.wizhabit.domain.model.HabitReminder
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reminderId = inputData.getString(KEY_REMINDER_ID) ?: return Result.success()
        val app = applicationContext as? WizHabitApplication ?: return Result.success()
        val prefs = app.container.preferencesRepository.preferencesFlow.first()
        if (!prefs.remindersEnabled) return Result.success()
        val db = app.container.database

        val reminderEntity = db.reminderDao().getById(reminderId) ?: return Result.success()
        if (!reminderEntity.isEnabled) return Result.success()

        val habitEntity = db.habitDao().getHabitById(reminderEntity.habitId) ?: return Result.success()
        if (habitEntity.isArchived || habitEntity.isPaused) return Result.success()

        val today = LocalDate.now()
        val scheduleEntity = db.scheduleDao().getForHabit(habitEntity.id)
        val schedule = if (scheduleEntity != null) {
            HabitSchedule(
                id = scheduleEntity.id,
                habitId = scheduleEntity.habitId,
                scheduleType = runCatching { ScheduleType.valueOf(scheduleEntity.scheduleType) }.getOrDefault(ScheduleType.DAILY),
                daysOfWeekMask = scheduleEntity.daysOfWeekMask,
                targetCount = scheduleEntity.targetCount,
                intervalDays = scheduleEntity.intervalDays,
                startDate = LocalDate.parse(scheduleEntity.startDate),
                endDate = scheduleEntity.endDate?.let { LocalDate.parse(it) },
            )
        } else {
            HabitSchedule(
                id = "default_${habitEntity.id}",
                habitId = habitEntity.id,
                startDate = LocalDate.parse(habitEntity.startDate),
                endDate = habitEntity.endDate?.let { LocalDate.parse(it) },
            )
        }

        val todayLog = db.habitLogDao().getLog(habitEntity.id, today.toString())
        val isDueToday = ScheduleEvaluator.isScheduledOn(schedule, today)
        val alreadyCompleted = todayLog?.isCompleted == true

        if (isDueToday && !alreadyCompleted) {
            ReminderNotificationHelper.showReminderNotification(
                context = applicationContext,
                reminderId = reminderEntity.id,
                habitId = habitEntity.id,
                habitName = habitEntity.name,
                message = reminderEntity.message,
            )
        }

        // Schedule next occurrence
        val domainReminder = HabitReminder(
            id = reminderEntity.id,
            habitId = reminderEntity.habitId,
            isEnabled = reminderEntity.isEnabled,
            hour = reminderEntity.hour,
            minute = reminderEntity.minute,
            daysOfWeekMask = reminderEntity.daysOfWeekMask,
            message = reminderEntity.message,
        )
        ReminderScheduler.scheduleReminder(applicationContext, domainReminder)

        return Result.success()
    }

    companion object {
        const val KEY_REMINDER_ID = "reminder_id"
    }
}
