package `in`.wizhy.wizhabit.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WizHabitMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        WizHabitDatabase::class.java,
    )

    @Test
    fun migrateAll_1To3_preservesExistingData() {
        helper.createDatabase("wizhabit_migration_test.db", 1).apply {
            execSQL(
                """
                INSERT INTO categories (id, name, iconKey, colorHex, isDefault, sortOrder)
                VALUES ('cat_health', 'Health', 'heart', 4282084946, 1, 0)
                """.trimIndent(),
            )
            execSQL(
                """
                INSERT INTO habits (id, name, description, categoryId, iconKey, colorHex, trackingType, targetValue, unit, incrementValue, startDate, endDate, isArchived, isPaused, sortOrder, createdAtEpochMs, archivedAtEpochMs)
                VALUES ('hab_1', 'Walk', '', 'cat_health', 'run', 4282084946, 'BINARY', 1.0, '', 1.0, '2026-11-01', NULL, 0, 0, 0, 1000, NULL)
                """.trimIndent(),
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(
            "wizhabit_migration_test.db",
            3,
            true,
            WizHabitDatabase.MIGRATION_1_2,
            WizHabitDatabase.MIGRATION_2_3,
        )
        db.query("SELECT name FROM habits WHERE id = 'hab_1'").use { cursor ->
            assert(cursor.moveToFirst())
            assert(cursor.getString(0) == "Walk")
        }
        db.close()
    }
}
