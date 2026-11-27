package `in`.wizhy.wizhabit.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import `in`.wizhy.wizhabit.domain.calculation.StatsDashboardData
import `in`.wizhy.wizhabit.domain.model.GamificationConfig
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class StatsViewModel(
    repository: HabitRepository,
    today: LocalDate = LocalDate.now(),
) : ViewModel() {

    val uiState: StateFlow<StatsDashboardData> = repository
        .observeStatsDashboard(today)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsDashboardData(
                overallCompletionPercent = 0,
                totalCompletions = 0,
                currentDailyStreak = 0,
                bestDailyStreak = 0,
                totalXp = 0,
                levelProgress = GamificationConfig.calculateLevel(0),
                mostConsistentHabit = null,
                leastConsistentHabit = null,
                weeklyBars = emptyList(),
                monthlyBars = emptyList(),
                yearlyBars = emptyList(),
                categoryStats = emptyList(),
                habitAnalytics = emptyList(),
            ),
        )

    class Factory(private val repository: HabitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatsViewModel(repository) as T
        }
    }
}
