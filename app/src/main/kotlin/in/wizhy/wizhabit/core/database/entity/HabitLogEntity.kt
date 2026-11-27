package `in`.wizhy.wizhabit.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Daily completion and progress record for a habit.
 * Uses no cascading delete from HabitEntity so historical logs can be preserved
 * when a habit is deleted unless the user explicitly chooses to purge history.
 */
@Entity(
    tableName = "habit_logs",
    indices = [
        Index(value = ["habitId", "date"], unique = true),
        Index(value = ["date"]),
    ],
)
data class HabitLogEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val date: String, // ISO-8601 yyyy-MM-dd
    val isCompleted: Boolean,
    val progressValue: Double,
    val targetSnapshot: Double,
    val trackingTypeSnapshot: String,
    val completedAtEpochMs: Long?,
    val note: String?,
)

@Entity(
    tableName = "habit_progress_entries",
    indices = [
        Index(value = ["habitId", "date"]),
    ],
)
data class HabitProgressEntryEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val date: String, // ISO-8601 yyyy-MM-dd
    val deltaValue: Double,
    val recordedAtEpochMs: Long,
)
