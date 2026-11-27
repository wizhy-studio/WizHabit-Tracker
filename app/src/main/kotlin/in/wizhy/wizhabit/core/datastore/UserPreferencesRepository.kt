package `in`.wizhy.wizhabit.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.domain.model.DailyGoalType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import java.time.DayOfWeek

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "wizhabit_settings",
)

@Serializable
data class UserPreferences(
    val themeMode: String = WizHabitThemeMode.SYSTEM.name,
    val use24HourFormat: Boolean = false,
    val firstDayOfWeek: String = DayOfWeek.MONDAY.name,
    val dailyGoalType: String = DailyGoalType.AT_LEAST_ONE.name,
    val remindersEnabled: Boolean = true,
    val defaultReminderHour: Int = 8,
    val defaultReminderMinute: Int = 0,
    val hapticFeedbackEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
) {
    fun resolvedThemeMode(): WizHabitThemeMode =
        runCatching { WizHabitThemeMode.valueOf(themeMode) }.getOrDefault(WizHabitThemeMode.SYSTEM)

    fun resolvedFirstDayOfWeek(): DayOfWeek =
        runCatching { DayOfWeek.valueOf(firstDayOfWeek) }.getOrDefault(DayOfWeek.MONDAY)

    fun resolvedDailyGoalType(): DailyGoalType =
        runCatching { DailyGoalType.valueOf(dailyGoalType) }.getOrDefault(DailyGoalType.AT_LEAST_ONE)
}

class UserPreferencesRepository(
    private val context: Context,
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val FIRST_DAY_OF_WEEK = stringPreferencesKey("first_day_of_week")
        val DAILY_GOAL_TYPE = stringPreferencesKey("daily_goal_type")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val DEFAULT_REMINDER_HOUR = intPreferencesKey("default_reminder_hour")
        val DEFAULT_REMINDER_MINUTE = intPreferencesKey("default_reminder_minute")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.userPreferencesDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE] ?: WizHabitThemeMode.SYSTEM.name,
            use24HourFormat = prefs[Keys.USE_24_HOUR] ?: false,
            firstDayOfWeek = prefs[Keys.FIRST_DAY_OF_WEEK] ?: DayOfWeek.MONDAY.name,
            dailyGoalType = prefs[Keys.DAILY_GOAL_TYPE] ?: DailyGoalType.AT_LEAST_ONE.name,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            defaultReminderHour = prefs[Keys.DEFAULT_REMINDER_HOUR] ?: 8,
            defaultReminderMinute = prefs[Keys.DEFAULT_REMINDER_MINUTE] ?: 0,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        )
    }

    suspend fun setThemeMode(mode: WizHabitThemeMode) {
        context.userPreferencesDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun setFirstDayOfWeek(day: DayOfWeek) {
        context.userPreferencesDataStore.edit { it[Keys.FIRST_DAY_OF_WEEK] = day.name }
    }

    suspend fun setDailyGoalType(goalType: DailyGoalType) {
        context.userPreferencesDataStore.edit { it[Keys.DAILY_GOAL_TYPE] = goalType.name }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setDefaultReminderTime(hour: Int, minute: Int) {
        context.userPreferencesDataStore.edit {
            it[Keys.DEFAULT_REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.DEFAULT_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun restoreAll(prefs: UserPreferences) {
        context.userPreferencesDataStore.edit {
            it[Keys.THEME_MODE] = prefs.resolvedThemeMode().name
            it[Keys.USE_24_HOUR] = prefs.use24HourFormat
            it[Keys.FIRST_DAY_OF_WEEK] = prefs.resolvedFirstDayOfWeek().name
            it[Keys.DAILY_GOAL_TYPE] = prefs.resolvedDailyGoalType().name
            it[Keys.REMINDERS_ENABLED] = prefs.remindersEnabled
            it[Keys.DEFAULT_REMINDER_HOUR] = prefs.defaultReminderHour.coerceIn(0, 23)
            it[Keys.DEFAULT_REMINDER_MINUTE] = prefs.defaultReminderMinute.coerceIn(0, 59)
            it[Keys.HAPTIC_ENABLED] = prefs.hapticFeedbackEnabled
            it[Keys.SOUND_ENABLED] = prefs.soundEnabled
        }
    }
}
