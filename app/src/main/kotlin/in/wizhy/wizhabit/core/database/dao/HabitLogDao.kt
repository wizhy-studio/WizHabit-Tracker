package `in`.wizhy.wizhabit.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import `in`.wizhy.wizhabit.core.database.entity.HabitLogEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitProgressEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitLogDao {
    @Query("SELECT * FROM habit_logs")
    fun observeAllLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllLogsOnce(): List<HabitLogEntity>

    @Query("SELECT * FROM habit_logs WHERE date = :date")
    fun observeLogsForDate(date: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE date >= :startDate AND date <= :endDate")
    fun observeLogsInRange(startDate: String, endDate: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY date DESC")
    fun observeLogsForHabit(habitId: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getLog(habitId: String, date: String): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: String)

    @Query("SELECT * FROM habit_progress_entries WHERE habitId = :habitId AND date = :date ORDER BY recordedAtEpochMs DESC")
    fun observeProgressEntries(habitId: String, date: String): Flow<List<HabitProgressEntryEntity>>

    @Query("SELECT * FROM habit_progress_entries WHERE habitId = :habitId AND date = :date ORDER BY recordedAtEpochMs DESC LIMIT 1")
    suspend fun getLatestProgressEntry(habitId: String, date: String): HabitProgressEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressEntry(entry: HabitProgressEntryEntity)

    @Query("DELETE FROM habit_progress_entries WHERE id = :entryId")
    suspend fun deleteProgressEntryById(entryId: String)

    @Query("DELETE FROM habit_progress_entries WHERE habitId = :habitId AND date = :date")
    suspend fun deleteProgressEntriesForDate(habitId: String, date: String)

    @Query("DELETE FROM habit_progress_entries WHERE habitId = :habitId")
    suspend fun deleteAllProgressEntriesForHabit(habitId: String)
}
