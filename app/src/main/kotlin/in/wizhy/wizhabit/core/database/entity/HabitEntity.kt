package `in`.wizhy.wizhabit.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "habits",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["isArchived", "sortOrder"]),
    ],
)
data class HabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val categoryId: String,
    val iconKey: String,
    val colorHex: Long,
    val trackingType: String, // "BINARY" or "MEASURABLE"
    val targetValue: Double,
    val unit: String,
    val incrementValue: Double,
    val startDate: String, // ISO-8601 yyyy-MM-dd
    val endDate: String?, // nullable ISO-8601 yyyy-MM-dd
    val isArchived: Boolean,
    val isPaused: Boolean,
    val sortOrder: Int,
    val createdAtEpochMs: Long,
    val archivedAtEpochMs: Long?,
)
