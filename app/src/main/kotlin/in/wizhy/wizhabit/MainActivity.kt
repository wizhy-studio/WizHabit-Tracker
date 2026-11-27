package `in`.wizhy.wizhabit

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.wizhabit.core.datastore.UserPreferences
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.navigation.WizHabitAppShell
import `in`.wizhy.wizhabit.core.notifications.ReminderNotificationHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var deepLinkHabitIdState by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkHabitIdState = intent?.getStringExtra(ReminderNotificationHelper.EXTRA_HABIT_ID)

        val container = (application as WizHabitApplication).container
        setContent {
            val prefs by container.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = UserPreferences())
            val scope = rememberCoroutineScope()

            WizHabitTheme(themeMode = prefs.resolvedThemeMode()) {
                WizHabitAppShell(
                    repository = container.habitRepository,
                    preferences = prefs,
                    preferencesRepository = container.preferencesRepository,
                    backupManager = container.backupManager,
                    onThemeModeChange = { mode ->
                        scope.launch { container.preferencesRepository.setThemeMode(mode) }
                    },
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
