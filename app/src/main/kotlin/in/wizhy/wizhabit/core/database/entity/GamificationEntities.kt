package `in`.wizhy.wizhabit.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_achievements",
    indices = [
        Index(value = ["achievementCode"], unique = true),
    ],
)
data class UserAchievementEntity(
    @PrimaryKey val id: String,
    val achievementCode: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val unlockedAtEpochMs: Long,
    val contextDate: String,
)

@Entity(
    tableName = "streak_shields",
    indices = [
        Index(value = ["eventType", "date", "source"], unique = true),
    ],
)
data class StreakShieldEntity(
    @PrimaryKey val id: String,
    val eventType: String, // "EARNED" or "CONSUMED"
    val date: String, // ISO yyyy-MM-dd
    val source: String,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "weekly_rewards",
    indices = [
        Index(value = ["weekStartDate", "tier"], unique = true),
    ],
)
data class WeeklyRewardEntity(
    @PrimaryKey val id: String,
    val weekStartDate: String, // ISO yyyy-MM-dd
    val tier: Int, // 3, 5, or 7
    val xpAwarded: Int,
    val awardedAtEpochMs: Long,
)
