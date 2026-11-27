package `in`.wizhy.wizhabit.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["habitId"]),
    ],
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val isEnabled: Boolean,
    val hour: Int,
    val minute: Int,
    val daysOfWeekMask: Int,
    val message: String,
)
