package `in`.wizhy.wizhabit.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import `in`.wizhy.wizhabit.core.database.dao.CategoryDao
import `in`.wizhy.wizhabit.core.database.dao.HabitDao
import `in`.wizhy.wizhabit.core.database.dao.HabitLogDao
import `in`.wizhy.wizhabit.core.database.dao.XpTransactionDao
import `in`.wizhy.wizhabit.core.database.entity.CategoryEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitLogEntity
import `in`.wizhy.wizhabit.core.database.entity.HabitProgressEntryEntity
import `in`.wizhy.wizhabit.core.database.entity.XPTransactionEntity

@Database(
    entities = [
        CategoryEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        HabitProgressEntryEntity::class,
        XPTransactionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class WizHabitDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun xpTransactionDao(): XpTransactionDao

    companion object {
        fun build(context: Context): WizHabitDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                WizHabitDatabase::class.java,
                "wizhabit.db",
            ).build()
        }
    }
}
