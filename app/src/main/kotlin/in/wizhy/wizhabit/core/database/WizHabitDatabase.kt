package `in`.wizhy.wizhabit.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import `in`.wizhy.wizhabit.core.database.dao.BackupDao
import `in`.wizhy.wizhabit.core.database.dao.CategoryDao
import `in`.wizhy.wizhabit.core.database.dao.GamificationDao
import `in`.wizhy.wizhabit.core.database.dao.HabitDao
import `in`.wizhy.wizhabit.core.database.dao.HabitLogDao
import `in`.wizhy.wizhabit.core.database.dao.ReminderDao
import `in`.wizhy.wizhabit.core.database.dao.ScheduleDao
import `in`.wizhy.wizhabit.core.database.dao.XpTransactionDao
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

@Database(
    entities = [
        CategoryEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        HabitProgressEntryEntity::class,
        XPTransactionEntity::class,
        HabitScheduleEntity::class,
        ReminderEntity::class,
        UserAchievementEntity::class,
        StreakShieldEntity::class,
        WeeklyRewardEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class WizHabitDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun xpTransactionDao(): XpTransactionDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun reminderDao(): ReminderDao
    abstract fun gamificationDao(): GamificationDao
    abstract fun backupDao(): BackupDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habit_schedules` (
                        `id` TEXT NOT NULL,
                        `habitId` TEXT NOT NULL,
                        `scheduleType` TEXT NOT NULL,
                        `daysOfWeekMask` INTEGER NOT NULL,
                        `targetCount` INTEGER NOT NULL,
                        `intervalDays` INTEGER NOT NULL,
                        `startDate` TEXT NOT NULL,
                        `endDate` TEXT,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`habitId`) REFERENCES `habits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_habit_schedules_habitId` ON `habit_schedules` (`habitId`)",
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reminders` (
                        `id` TEXT NOT NULL,
                        `habitId` TEXT NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `hour` INTEGER NOT NULL,
                        `minute` INTEGER NOT NULL,
                        `daysOfWeekMask` INTEGER NOT NULL,
                        `message` TEXT NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`habitId`) REFERENCES `habits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_reminders_habitId` ON `reminders` (`habitId`)",
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_achievements` (
                        `id` TEXT NOT NULL,
                        `achievementCode` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `xpReward` INTEGER NOT NULL,
                        `unlockedAtEpochMs` INTEGER NOT NULL,
                        `contextDate` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_user_achievements_achievementCode` ON `user_achievements` (`achievementCode`)",
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `streak_shields` (
                        `id` TEXT NOT NULL,
                        `eventType` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        `createdAtEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_streak_shields_eventType_date_source` ON `streak_shields` (`eventType`, `date`, `source`)",
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `weekly_rewards` (
                        `id` TEXT NOT NULL,
                        `weekStartDate` TEXT NOT NULL,
                        `tier` INTEGER NOT NULL,
                        `xpAwarded` INTEGER NOT NULL,
                        `awardedAtEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_weekly_rewards_weekStartDate_tier` ON `weekly_rewards` (`weekStartDate`, `tier`)",
                )
            }
        }

        fun build(context: Context): WizHabitDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                WizHabitDatabase::class.java,
                "wizhabit.db",
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
        }
    }
}
