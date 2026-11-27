package `in`.wizhy.wizhabit.core.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.domain.calculation.ScheduleEvaluator
import `in`.wizhy.wizhabit.domain.model.HabitReminder
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    fun uniqueWorkName(reminderId: String): String = "wizhabit_reminder_$reminderId"

    fun scheduleReminder(context: Context, reminder: HabitReminder) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!reminder.isEnabled) {
            workManager.cancelUniqueWork(uniqueWorkName(reminder.id))
            return
        }

        val now = ZonedDateTime.now()
        val nextTrigger = ScheduleEvaluator.nextReminderTrigger(reminder, now) ?: run {
            workManager.cancelUniqueWork(uniqueWorkName(reminder.id))
            return
        }

        val delayMillis = Duration.between(now, nextTrigger).toMillis().coerceAtLeast(1_000L)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_REMINDER_ID to reminder.id))
            .build()

        workManager.enqueueUniqueWork(
            uniqueWorkName(reminder.id),
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun cancelReminder(context: Context, reminderId: String) {
        WorkManager.getInstance(context.applicationContext)
            .cancelUniqueWork(uniqueWorkName(reminderId))
    }

    fun cancelReminders(context: Context, reminderIds: List<String>) {
        val wm = WorkManager.getInstance(context.applicationContext)
        reminderIds.forEach { id ->
            wm.cancelUniqueWork(uniqueWorkName(id))
        }
    }

    suspend fun rescheduleAllEnabledReminders(context: Context, database: WizHabitDatabase) {
        val enabled = database.reminderDao().getAllEnabled()
        enabled.forEach { entity ->
            val habit = database.habitDao().getHabitById(entity.habitId)
            if (habit == null || habit.isArchived || habit.isPaused) {
                cancelReminder(context, entity.id)
            } else {
                scheduleReminder(
                    context = context,
                    reminder = HabitReminder(
                        id = entity.id,
                        habitId = entity.habitId,
                        isEnabled = entity.isEnabled,
                        hour = entity.hour,
                        minute = entity.minute,
                        daysOfWeekMask = entity.daysOfWeekMask,
                        message = entity.message,
                    ),
                )
            }
        }
    }
}
