package `in`.wizhy.wizhabit.data.repository

import `in`.wizhy.wizhabit.domain.model.LevelProgress
import `in`.wizhy.wizhabit.domain.model.MilestoneDefinition
import java.time.LocalDate

data class AchievementDisplayItem(
    val definition: MilestoneDefinition,
    val isUnlocked: Boolean,
    val unlockedDate: String?,
)

data class ShieldEventItem(
    val id: String,
    val eventType: String,
    val date: String,
    val source: String,
)

data class XpLedgerItem(
    val id: String,
    val sourceType: String,
    val amount: Int,
    val date: String,
    val description: String,
)

data class WeeklyTierDisplay(
    val tierDays: Int,
    val xpReward: Int,
    val isUnlockedThisWeek: Boolean,
)

data class ProfileScreenData(
    val totalXp: Int,
    val levelProgress: LevelProgress,
    val currentDailyStreak: Int,
    val bestDailyStreak: Int,
    val totalCompletedHabits: Int,
    val availableShields: Int,
    val maxShields: Int,
    val shieldHistory: List<ShieldEventItem>,
    val qualifyingDaysThisWeek: Int,
    val weeklyTiers: List<WeeklyTierDisplay>,
    val achievements: List<AchievementDisplayItem>,
    val recentXpTransactions: List<XpLedgerItem>,
    val today: LocalDate,
)
