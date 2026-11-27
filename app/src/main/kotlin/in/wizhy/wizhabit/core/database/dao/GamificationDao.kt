package `in`.wizhy.wizhabit.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import `in`.wizhy.wizhabit.core.database.entity.StreakShieldEntity
import `in`.wizhy.wizhabit.core.database.entity.UserAchievementEntity
import `in`.wizhy.wizhabit.core.database.entity.WeeklyRewardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GamificationDao {
    @Query("SELECT * FROM user_achievements ORDER BY unlockedAtEpochMs DESC")
    fun observeAchievements(): Flow<List<UserAchievementEntity>>

    @Query("SELECT * FROM user_achievements")
    suspend fun getAllAchievementsOnce(): List<UserAchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievementIgnore(entity: UserAchievementEntity): Long

    @Query("SELECT * FROM streak_shields ORDER BY createdAtEpochMs DESC")
    fun observeShieldEvents(): Flow<List<StreakShieldEntity>>

    @Query("SELECT * FROM streak_shields")
    suspend fun getAllShieldEventsOnce(): List<StreakShieldEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertShieldEventIgnore(entity: StreakShieldEntity): Long

    @Query("SELECT * FROM weekly_rewards ORDER BY weekStartDate DESC, tier DESC")
    fun observeWeeklyRewards(): Flow<List<WeeklyRewardEntity>>

    @Query("SELECT * FROM weekly_rewards")
    suspend fun getAllWeeklyRewardsOnce(): List<WeeklyRewardEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWeeklyRewardIgnore(entity: WeeklyRewardEntity): Long
}
