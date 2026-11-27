package `in`.wizhy.wizhabit.core.common

import android.content.Context
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.core.notifications.ReminderNotificationHelper
import `in`.wizhy.wizhabit.core.notifications.WorkManagerReminderController
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WizHabitAppContainer(context: Context) {
    val database: WizHabitDatabase = WizHabitDatabase.build(context)
    val habitRepository: HabitRepository = HabitRepository(
        database = database,
        reminderController = WorkManagerReminderController(context),
    )

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        ReminderNotificationHelper.ensureChannel(context)
        appScope.launch {
            habitRepository.ensureDefaultCategoriesSeeded()
        }
    }
}
