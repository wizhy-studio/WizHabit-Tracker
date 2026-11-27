package `in`.wizhy.wizhabit.domain.model

import java.time.LocalDate

enum class DailyGoalType(val label: String) {
    AT_LEAST_ONE("At least 1 habit"),
    PERCENT_50("50% of scheduled"),
    PERCENT_75("75% of scheduled"),
    ALL_SCHEDULED("All scheduled habits"),
}

data class MilestoneDefinition(
    val code: String,
    val days: Int,
    val title: String,
    val description: String,
    val xpReward: Int,
)

object GamificationConfig {
    const val HABIT_COMPLETION_XP = 10
    const val DAILY_GOAL_BONUS_XP = 20
    const val ALL_HABITS_BONUS_XP = 10
    const val MAX_STREAK_SHIELDS = 1
    const val SHIELD_UNLOCK_STREAK_DAYS = 7

    val weeklyRewardTiers: Map<Int, Int> = mapOf(
        3 to 25,
        5 to 50,
        7 to 100,
    )

    val milestones: List<MilestoneDefinition> = listOf(
        MilestoneDefinition("MILESTONE_3", 3, "Starter", "Maintain a 3-day momentum streak", 25),
        MilestoneDefinition("MILESTONE_7", 7, "Week Warrior", "Maintain a 7-day momentum streak", 50),
        MilestoneDefinition("MILESTONE_14", 14, "Consistency Builder", "Maintain a 14-day momentum streak", 100),
        MilestoneDefinition("MILESTONE_30", 30, "Monthly Champion", "Maintain a 30-day momentum streak", 200),
        MilestoneDefinition("MILESTONE_60", 60, "Discipline Master", "Maintain a 60-day momentum streak", 350),
        MilestoneDefinition("MILESTONE_100", 100, "Century Club", "Maintain a 100-day momentum streak", 500),
        MilestoneDefinition("MILESTONE_365", 365, "Legendary Year", "Maintain a 365-day momentum streak", 1000),
    )

    fun calculateLevel(totalXp: Int): LevelProgress {
        val safeXp = totalXp.coerceAtLeast(0)
        val xpPerLevel = 250
        val level = (safeXp / xpPerLevel) + 1
        val xpIntoLevel = safeXp % xpPerLevel
        return LevelProgress(
            level = level,
            totalXp = safeXp,
            xpIntoCurrentLevel = xpIntoLevel,
            xpRequiredForNextLevel = xpPerLevel,
        )
    }
}

data class LevelProgress(
    val level: Int,
    val totalXp: Int,
    val xpIntoCurrentLevel: Int,
    val xpRequiredForNextLevel: Int,
) {
    val progressRatio: Float
        get() = (xpIntoCurrentLevel.toFloat() / xpRequiredForNextLevel.toFloat()).coerceIn(0f, 1f)
}

data class DailyStreakResult(
    val currentStreak: Int,
    val bestStreak: Int,
    val qualifiedDates: Set<LocalDate>,
    val shieldProtectedDates: Set<LocalDate>,
    val isTodayQualified: Boolean,
)

data class HabitStreakResult(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalCompletions: Int,
    val completionRatePercent: Int,
)
