package `in`.wizhy.wizhabit.feature.backup

import androidx.room.withTransaction
import `in`.wizhy.wizhabit.core.database.WizHabitDatabase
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
import `in`.wizhy.wizhabit.core.datastore.UserPreferences
import `in`.wizhy.wizhabit.core.datastore.UserPreferencesRepository
import `in`.wizhy.wizhabit.core.notifications.NoOpReminderController
import `in`.wizhy.wizhabit.core.notifications.ReminderController
import `in`.wizhy.wizhabit.domain.model.HabitReminder
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class BackupManager(
    private val database: WizHabitDatabase,
    private val preferencesRepository: UserPreferencesRepository? = null,
    private val reminderController: ReminderController = NoOpReminderController,
) {
    private val dao = database.backupDao()
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val canonicalJson = Json {
        prettyPrint = false
        encodeDefaults = true
    }

    suspend fun exportToJsonString(
        appVersionName: String,
        preferences: UserPreferences = UserPreferences(),
    ): String {
        val payload = WizHabitBackupPayload(
            categories = dao.getAllCategories().map {
                BackupCategory(it.id, it.name, it.iconKey, it.colorHex, it.isDefault, it.sortOrder)
            },
            habits = dao.getAllHabits().map {
                BackupHabit(
                    it.id, it.name, it.description, it.categoryId, it.iconKey, it.colorHex,
                    it.trackingType, it.targetValue, it.unit, it.incrementValue,
                    it.startDate, it.endDate, it.isArchived, it.isPaused, it.sortOrder,
                    it.createdAtEpochMs, it.archivedAtEpochMs,
                )
            },
            schedules = dao.getAllSchedules().map {
                BackupSchedule(
                    it.id, it.habitId, it.scheduleType, it.daysOfWeekMask,
                    it.targetCount, it.intervalDays, it.startDate, it.endDate,
                )
            },
            habitLogs = dao.getAllLogs().map {
                BackupHabitLog(
                    it.id, it.habitId, it.date, it.isCompleted, it.progressValue,
                    it.targetSnapshot, it.trackingTypeSnapshot, it.completedAtEpochMs, it.note,
                )
            },
            progressEntries = dao.getAllProgressEntries().map {
                BackupProgressEntry(it.id, it.habitId, it.date, it.deltaValue, it.recordedAtEpochMs)
            },
            reminders = dao.getAllReminders().map {
                BackupReminder(it.id, it.habitId, it.isEnabled, it.hour, it.minute, it.daysOfWeekMask, it.message)
            },
            xpTransactions = dao.getAllXpTransactions().map {
                BackupXpTransaction(
                    it.id, it.referenceKey, it.sourceType, it.amount, it.date, it.description, it.createdAtEpochMs,
                )
            },
            userAchievements = dao.getAllAchievements().map {
                BackupAchievement(
                    it.id, it.achievementCode, it.title, it.description, it.xpReward, it.unlockedAtEpochMs, it.contextDate,
                )
            },
            streakShields = dao.getAllStreakShields().map {
                BackupStreakShield(it.id, it.eventType, it.date, it.source, it.createdAtEpochMs)
            },
            weeklyRewards = dao.getAllWeeklyRewards().map {
                BackupWeeklyReward(it.id, it.weekStartDate, it.tier, it.xpAwarded, it.awardedAtEpochMs)
            },
            preferences = preferences,
        )

        val checksum = computeSha256(canonicalJson.encodeToString(payload))
        val envelope = WizHabitBackupEnvelope(
            backupFormatVersion = CURRENT_FORMAT_VERSION,
            createdAtIso = ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            appVersionName = appVersionName,
            checksumSha256 = checksum,
            payload = payload,
        )
        return json.encodeToString(envelope)
    }

    fun parseAndValidate(rawJson: String): RestoreValidationResult {
        if (rawJson.isBlank()) {
            return RestoreValidationResult.Invalid("The selected backup file is empty.")
        }
        val envelope = runCatching {
            json.decodeFromString<WizHabitBackupEnvelope>(rawJson)
        }.getOrElse {
            return RestoreValidationResult.Invalid("Invalid backup file format. Please select a valid WizHabit JSON backup.")
        }

        if (envelope.backupFormatVersion !in SUPPORTED_VERSIONS) {
            return RestoreValidationResult.Invalid(
                "Unsupported backup version (${envelope.backupFormatVersion}). Please update WizHabit.",
            )
        }

        val expectedChecksum = computeSha256(canonicalJson.encodeToString(envelope.payload))
        if (!expectedChecksum.equals(envelope.checksumSha256, ignoreCase = true)) {
            return RestoreValidationResult.Invalid("Backup integrity check failed. The file may be corrupted or modified.")
        }

        val payload = envelope.payload
        return RestoreValidationResult.Valid(
            envelope = envelope,
            preview = RestorePreview(
                createdAtIso = envelope.createdAtIso,
                appVersionName = envelope.appVersionName,
                habitCount = payload.habits.size,
                logCount = payload.habitLogs.size,
                achievementCount = payload.userAchievements.size,
                xpTransactionCount = payload.xpTransactions.size,
            ),
        )
    }

    suspend fun restoreFromEnvelope(envelope: WizHabitBackupEnvelope) {
        val payload = envelope.payload
        val existingReminderIds = dao.getAllReminders().map { it.id }

        database.withTransaction {
            // Clear in foreign-key-safe order
            dao.clearReminders()
            dao.clearSchedules()
            dao.clearProgressEntries()
            dao.clearLogs()
            dao.clearXpTransactions()
            dao.clearAchievements()
            dao.clearStreakShields()
            dao.clearWeeklyRewards()
            dao.clearHabits()
            dao.clearCategories()

            dao.insertCategories(
                payload.categories.map {
                    CategoryEntity(it.id, it.name, it.iconKey, it.colorHex, it.isDefault, it.sortOrder)
                },
            )
            dao.insertHabits(
                payload.habits.map {
                    HabitEntity(
                        it.id, it.name, it.description, it.categoryId, it.iconKey, it.colorHex,
                        it.trackingType, it.targetValue, it.unit, it.incrementValue,
                        it.startDate, it.endDate, it.isArchived, it.isPaused, it.sortOrder,
                        it.createdAtEpochMs, it.archivedAtEpochMs,
                    )
                },
            )
            dao.insertSchedules(
                payload.schedules.map {
                    HabitScheduleEntity(
                        it.id, it.habitId, it.scheduleType, it.daysOfWeekMask,
                        it.targetCount, it.intervalDays, it.startDate, it.endDate,
                    )
                },
            )
            dao.insertLogs(
                payload.habitLogs.map {
                    HabitLogEntity(
                        it.id, it.habitId, it.date, it.isCompleted, it.progressValue,
                        it.targetSnapshot, it.trackingTypeSnapshot, it.completedAtEpochMs, it.note,
                    )
                },
            )
            dao.insertProgressEntries(
                payload.progressEntries.map {
                    HabitProgressEntryEntity(it.id, it.habitId, it.date, it.deltaValue, it.recordedAtEpochMs)
                },
            )
            dao.insertReminders(
                payload.reminders.map {
                    ReminderEntity(it.id, it.habitId, it.isEnabled, it.hour, it.minute, it.daysOfWeekMask, it.message)
                },
            )
            dao.insertXpTransactions(
                payload.xpTransactions.map {
                    XPTransactionEntity(
                        it.id, it.referenceKey, it.sourceType, it.amount, it.date, it.description, it.createdAtEpochMs,
                    )
                },
            )
            dao.insertAchievements(
                payload.userAchievements.map {
                    UserAchievementEntity(
                        it.id, it.achievementCode, it.title, it.description, it.xpReward, it.unlockedAtEpochMs, it.contextDate,
                    )
                },
            )
            dao.insertStreakShields(
                payload.streakShields.map {
                    StreakShieldEntity(it.id, it.eventType, it.date, it.source, it.createdAtEpochMs)
                },
            )
            dao.insertWeeklyRewards(
                payload.weeklyRewards.map {
                    WeeklyRewardEntity(it.id, it.weekStartDate, it.tier, it.xpAwarded, it.awardedAtEpochMs)
                },
            )
        }

        preferencesRepository?.restoreAll(payload.preferences)

        // Cancel old reminders and reschedule active restored ones
        reminderController.cancelAll(existingReminderIds)
        val activeHabitIds = payload.habits.filter { !it.isArchived && !it.isPaused }.map { it.id }.toSet()
        payload.reminders
            .filter { it.isEnabled && it.habitId in activeHabitIds }
            .forEach {
                reminderController.schedule(
                    HabitReminder(it.id, it.habitId, it.isEnabled, it.hour, it.minute, it.daysOfWeekMask, it.message),
                )
            }
    }

    private fun computeSha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        const val CURRENT_FORMAT_VERSION = 1
        val SUPPORTED_VERSIONS = setOf(1)
    }
}
