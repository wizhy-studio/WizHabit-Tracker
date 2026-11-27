package `in`.wizhy.wizhabit.core.common

import android.content.Context
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WizHabitAppContainer(context: Context) {
    val database: WizHabitDatabase = WizHabitDatabase.build(context)
    val habitRepository: HabitRepository = HabitRepository(database)

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        appScope.launch {
            habitRepository.ensureDefaultCategoriesSeeded()
        }
    }
}
