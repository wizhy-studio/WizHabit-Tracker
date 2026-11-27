package `in`.wizhy.wizhabit.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import `in`.wizhy.wizhabit.core.database.entity.CategoryEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitLogEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitProgressEntryEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitScheduleEntity
import `in`.wizhy.wizhabit.core.database.entity.ReminderEntity
import `in`.wizhy.wizhabit.core.database.entity.StreakShieldEntity
import `in`.wizhy.wizhabit.core.database.entity.UserAchievementEntity
import `in`.wizhy.wizhabit.core.database.entity.WeeklyRewardEntity
import `in`.wizhy.wizhabit.core.database.entity.XPTransactionEntity

@Dao
interface BackupDao {
    @Query("SELECT * FROM categories")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Query("SELECT * FROM habits")
    suspend fun getAllHabits(): List<HabitEntity>

    @Query("SELECT * FROM habit_schedules")
    suspend fun getAllSchedules(): List<HabitScheduleEntity>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllLogs(): List<HabitLogEntity>

    @Query("SELECT * FROM habit_progress_entries")
    suspend fun getAllProgressEntries(): List<HabitProgressEntryEntity>

    @Query("SELECT * FROM reminders")
    suspend fun getAllReminders(): List<ReminderEntity>

    @Query("SELECT * FROM xp_transactions")
    suspend fun getAllXpTransactions(): List<XPTransactionEntity>

    @Query("SELECT * FROM user_achievements")
    suspend fun getAllAchievements(): List<UserAchievementEntity>

    @Query("SELECT * FROM streak_shields")
    suspend fun getAllStreakShields(): List<StreakShieldEntity>

    @Query("SELECT * FROM weekly_rewards")
    suspend fun getAllWeeklyRewards(): List<WeeklyRewardEntity>

    @Query("DELETE FROM reminders")
    suspend fun clearReminders()

    @Query("DELETE FROM habit_schedules")
    suspend fun clearSchedules()

    @Query("DELETE FROM habit_progress_entries")
    suspend fun clearProgressEntries()

    @Query("DELETE FROM habit_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM xp_transactions")
    suspend fun clearXpTransactions()

    @Query("DELETE FROM user_achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM streak_shields")
    suspend fun clearStreakShields()

    @Query("DELETE FROM weekly_rewards")
    suspend fun clearWeeklyRewards()

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(items: List<HabitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedules(items: List<HabitScheduleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(items: List<HabitLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressEntries(items: List<HabitProgressEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(items: List<ReminderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertXpTransactions(items: List<XPTransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(items: List<UserAchievementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreakShields(items: List<StreakShieldEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyRewards(items: List<WeeklyRewardEntity>)
}
