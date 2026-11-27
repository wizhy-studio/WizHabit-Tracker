package `in`.wizhy.wizhabit.feature.backup

import `in`.wizhy.wizhabit.core.datastore.UserPreferences
import kotlinx.serialization.Serializable

@Serializable
data class BackupCategory(
    val id: String,
    val name: String,
    val iconKey: String,
    val colorHex: Long,
    val isDefault: Boolean,
    val sortOrder: Int,
)

@Serializable
data class BackupHabit(
    val id: String,
    val name: String,
    val description: String,
    val categoryId: String,
    val iconKey: String,
    val colorHex: Long,
    val trackingType: String,
    val targetValue: Double,
    val unit: String,
    val incrementValue: Double,
    val startDate: String,
    val endDate: String?,
    val isArchived: Boolean,
    val isPaused: Boolean,
    val sortOrder: Int,
    val createdAtEpochMs: Long,
    val archivedAtEpochMs: Long?,
)

@Serializable
data class BackupSchedule(
    val id: String,
    val habitId: String,
    val scheduleType: String,
    val daysOfWeekMask: Int,
    val targetCount: Int,
    val intervalDays: Int,
    val startDate: String,
    val endDate: String?,
)

@Serializable
data class BackupHabitLog(
    val id: String,
    val habitId: String,
    val date: String,
    val isCompleted: Boolean,
    val progressValue: Double,
    val targetSnapshot: Double,
    val trackingTypeSnapshot: String,
    val completedAtEpochMs: Long?,
    val note: String?,
)

@Serializable
data class BackupProgressEntry(
    val id: String,
    val habitId: String,
    val date: String,
    val deltaValue: Double,
    val recordedAtEpochMs: Long,
)

@Serializable
data class BackupReminder(
    val id: String,
    val habitId: String,
    val isEnabled: Boolean,
    val hour: Int,
    val minute: Int,
    val daysOfWeekMask: Int,
    val message: String,
)

@Serializable
data class BackupXpTransaction(
    val id: String,
    val referenceKey: String,
    val sourceType: String,
    val amount: Int,
    val date: String,
    val description: String,
    val createdAtEpochMs: Long,
)

@Serializable
data class BackupAchievement(
    val id: String,
    val achievementCode: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val unlockedAtEpochMs: Long,
    val contextDate: String,
)

@Serializable
data class BackupStreakShield(
    val id: String,
    val eventType: String,
    val date: String,
    val source: String,
    val createdAtEpochMs: Long,
)

@Serializable
data class BackupWeeklyReward(
    val id: String,
    val weekStartDate: String,
    val tier: Int,
    val xpAwarded: Int,
    val awardedAtEpochMs: Long,
)

@Serializable
data class WizHabitBackupPayload(
    val categories: List<BackupCategory>,
    val habits: List<BackupHabit>,
    val schedules: List<BackupSchedule>,
    val habitLogs: List<BackupHabitLog>,
    val progressEntries: List<BackupProgressEntry>,
    val reminders: List<BackupReminder>,
    val xpTransactions: List<BackupXpTransaction>,
    val userAchievements: List<BackupAchievement>,
    val streakShields: List<BackupStreakShield>,
    val weeklyRewards: List<BackupWeeklyReward>,
    val preferences: UserPreferences = UserPreferences(),
)

@Serializable
data class WizHabitBackupEnvelope(
    val backupFormatVersion: Int,
    val createdAtIso: String,
    val appVersionName: String,
    val checksumSha256: String,
    val payload: WizHabitBackupPayload,
)

data class RestorePreview(
    val createdAtIso: String,
    val appVersionName: String,
    val habitCount: Int,
    val logCount: Int,
    val achievementCount: Int,
    val xpTransactionCount: Int,
)

sealed interface RestoreValidationResult {
    data class Valid(
        val envelope: WizHabitBackupEnvelope,
        val preview: RestorePreview,
    ) : RestoreValidationResult

    data class Invalid(val reason: String) : RestoreValidationResult
}
