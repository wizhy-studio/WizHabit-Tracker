package `in`.wizhy.wizhabit.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import `in`.wizhy.wizhabit.domain.model.Category
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.TodayDashboardState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TodayViewModel(
    private val repository: HabitRepository,
    val today: LocalDate = LocalDate.now(),
) : ViewModel() {

    val dashboardState: StateFlow<TodayDashboardState> = repository
        .observeTodayDashboard(today)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodayDashboardState(
                date = today,
                dueHabits = emptyList(),
                totalActiveOrPausedCount = 0,
                pausedCount = 0,
                archivedCount = 0,
                todayXp = 0,
                totalXp = 0,
            ),
        )

    val categories: StateFlow<List<Category>> = repository
        .observeCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val archivedHabits: StateFlow<List<Habit>> = repository
        .observeArchivedHabits()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun toggleBinary(habitId: String) {
        viewModelScope.launch {
            repository.toggleBinaryCompletion(habitId, today)
        }
    }

    fun addMeasurableIncrement(habitId: String, delta: Double) {
        viewModelScope.launch {
            repository.addMeasurableProgress(habitId, today, delta)
        }
    }

    fun undoLastMeasurableEntry(habitId: String) {
        viewModelScope.launch {
            repository.undoLastProgressEntry(habitId, today)
        }
    }

    fun moveHabit(habitId: String, moveUp: Boolean) {
        viewModelScope.launch {
            val active = dashboardState.value.dueHabits.map { it.habit }
            repository.moveHabitOrder(habitId, moveUp, active)
        }
    }

    fun restoreHabit(habitId: String) {
        viewModelScope.launch {
            repository.restoreHabit(habitId)
        }
    }

    class Factory(private val repository: HabitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodayViewModel(repository) as T
        }
    }
}
