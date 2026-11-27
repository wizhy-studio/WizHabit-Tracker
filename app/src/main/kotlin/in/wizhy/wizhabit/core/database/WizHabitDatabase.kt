package `in`.wizhy.wizhabit.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import `in`.wizhy.wizhabit.core.database.dao.CategoryDao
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
    ],
    version = 2,
    exportSchema = true,
)
abstract class WizHabitDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun xpTransactionDao(): XpTransactionDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun reminderDao(): ReminderDao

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

        fun build(context: Context): WizHabitDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                WizHabitDatabase::class.java,
                "wizhabit.db",
            )
                .addMigrations(MIGRATION_1_2)
                .build()
        }
    }
}
