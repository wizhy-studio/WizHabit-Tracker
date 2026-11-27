package `in`.wizhy.wizhabit

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.core.navigation.WizHabitAppShell
import `in`.wizhy.wizhabit.core.notifications.ReminderNotificationHelper

class MainActivity : ComponentActivity() {
    private var deepLinkHabitIdState by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkHabitIdState = intent?.getStringExtra(ReminderNotificationHelper.EXTRA_HABIT_ID)

        val repository = (application as WizHabitApplication).container.habitRepository
        setContent {
            var themeMode by rememberSaveable { mutableStateOf(WizHabitThemeMode.SYSTEM) }
            WizHabitTheme(themeMode = themeMode) {
                WizHabitAppShell(
                    repository = repository,
                    themeMode = themeMode,
                    onThemeModeChange = { themeMode = it },
                    deepLinkHabitId = deepLinkHabitIdState,
                    onConsumeDeepLink = { deepLinkHabitIdState = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkHabitIdState = intent.getStringExtra(ReminderNotificationHelper.EXTRA_HABIT_ID)
    }
}
