package `in`.wizhy.wizhabit.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "habit_schedules",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["habitId"], unique = true),
    ],
)
data class HabitScheduleEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val scheduleType: String,
    val daysOfWeekMask: Int,
    val targetCount: Int,
    val intervalDays: Int,
    val startDate: String,
    val endDate: String?,
)
