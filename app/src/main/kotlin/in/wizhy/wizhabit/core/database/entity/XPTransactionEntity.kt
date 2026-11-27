package `in`.wizhy.wizhabit.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "xp_transactions",
    indices = [
        Index(value = ["referenceKey"], unique = true),
        Index(value = ["date"]),
    ],
)
data class XPTransactionEntity(
    @PrimaryKey val id: String,
    val referenceKey: String, // e.g., "HABIT_COMPLETE:<habitId>:<date>"
    val sourceType: String,
    val amount: Int,
    val date: String, // ISO-8601 yyyy-MM-dd
    val description: String,
    val createdAtEpochMs: Long,
)
