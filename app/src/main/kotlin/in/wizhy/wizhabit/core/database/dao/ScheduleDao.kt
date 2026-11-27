package `in`.wizhy.wizhabit.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import `in`.wizhy.wizhabit.core.database.entity.HabitScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM habit_schedules")
    fun observeAll(): Flow<List<HabitScheduleEntity>>

    @Query("SELECT * FROM habit_schedules")
    suspend fun getAllOnce(): List<HabitScheduleEntity>

    @Query("SELECT * FROM habit_schedules WHERE habitId = :habitId LIMIT 1")
    fun observeForHabit(habitId: String): Flow<HabitScheduleEntity?>

    @Query("SELECT * FROM habit_schedules WHERE habitId = :habitId LIMIT 1")
    suspend fun getForHabit(habitId: String): HabitScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(schedule: HabitScheduleEntity)
}
