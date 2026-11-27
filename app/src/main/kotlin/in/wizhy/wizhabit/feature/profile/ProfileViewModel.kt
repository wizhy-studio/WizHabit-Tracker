package `in`.wizhy.wizhabit.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.wizhabit.data.repository.HabitRepository
import `in`.wizhy.wizhabit.data.repository.ProfileScreenData
import `in`.wizhy.wizhabit.domain.model.GamificationConfig
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class ProfileViewModel(
    repository: HabitRepository,
    today: LocalDate = LocalDate.now(),
) : ViewModel() {

    val uiState: StateFlow<ProfileScreenData> = repository
        .observeProfileData(today)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileScreenData(
                totalXp = 0,
                levelProgress = GamificationConfig.calculateLevel(0),
                currentDailyStreak = 0,
                bestDailyStreak = 0,
                totalCompletedHabits = 0,
                availableShields = 0,
                maxShields = GamificationConfig.MAX_STREAK_SHIELDS,
                shieldHistory = emptyList(),
                qualifyingDaysThisWeek = 0,
                weeklyTiers = emptyList(),
                achievements = emptyList(),
                recentXpTransactions = emptyList(),
                today = today,
            ),
        )

    class Factory(private val repository: HabitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(repository) as T
        }
    }
}
