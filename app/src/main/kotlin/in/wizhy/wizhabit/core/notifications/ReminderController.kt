package `in`.wizhy.wizhabit.core.notifications

import android.content.Context
import `in`.wizhy.wizhabit.domain.model.HabitReminder

interface ReminderController {
    fun schedule(reminder: HabitReminder)
    fun cancel(reminderId: String)
    fun cancelAll(reminderIds: List<String>)
}

object NoOpReminderController : ReminderController {
    override fun schedule(reminder: HabitReminder) = Unit
    override fun cancel(reminderId: String) = Unit
    override fun cancelAll(reminderIds: List<String>) = Unit
}

class WorkManagerReminderController(
    private val context: Context,
) : ReminderController {
    override fun schedule(reminder: HabitReminder) {
        ReminderScheduler.scheduleReminder(context, reminder)
    }

    override fun cancel(reminderId: String) {
        ReminderScheduler.cancelReminder(context, reminderId)
    }

    override fun cancelAll(reminderIds: List<String>) {
        ReminderScheduler.cancelReminders(context, reminderIds)
    }
}
