package `in`.wizhy.wizhabit.feature.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.BuildConfig
import `in`.wizhy.wizhabit.core.datastore.UserPreferences
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitPrimaryButton
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitSecondaryButton
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitSnackbarHost
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitThemeMode
import `in`.wizhy.wizhabit.domain.model.DailyGoalType
import `in`.wizhy.wizhabit.feature.backup.BackupManager
import `in`.wizhy.wizhabit.feature.backup.RestoreValidationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    backupManager: BackupManager,
    onBack: () -> Unit,
    onThemeModeChange: (WizHabitThemeMode) -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onFirstDayOfWeekChange: (DayOfWeek) -> Unit,
    onDailyGoalChange: (DailyGoalType) -> Unit,
    onRemindersEnabledChange: (Boolean) -> Unit,
    onDefaultReminderTimeChange: (Int, Int) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localSnackbarHostState = remember { SnackbarHostState() }

    val notify: (String) -> Unit = { msg ->
        scope.launch { localSnackbarHostState.showSnackbar(msg) }
        onShowMessage(msg)
    }

    var showDefaultTimeDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf<RestoreValidationResult.Valid?>(null) }
    var restoreError by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val jsonText = backupManager.exportToJsonString(
                    appVersionName = BuildConfig.VERSION_NAME,
                    preferences = preferences,
                )
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(jsonText.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file")
                }
            }.onSuccess {
                notify("Backup exported successfully")
            }.onFailure {
                notify("Backup export failed")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val rawJson = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    }
                }.getOrNull()
            }
            if (rawJson == null) {
                restoreError = "Could not read the selected file."
                return@launch
            }
            when (val result = backupManager.parseAndValidate(rawJson)) {
                is RestoreValidationResult.Valid -> pendingRestore = result
                is RestoreValidationResult.Invalid -> restoreError = result.reason
            }
        }
    }

    val defaultTimeFormatted = LocalTime.of(
        preferences.defaultReminderHour.coerceIn(0, 23),
        preferences.defaultReminderMinute.coerceIn(0, 59),
    ).format(DateTimeFormatter.ofPattern(if (preferences.use24HourFormat) "HH:mm" else "h:mm a"))

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WizHabitTheme.colors.background,
        snackbarHost = { WizHabitSnackbarHost(hostState = localSnackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WizHabitTheme.colors.background,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(WizHabitSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.md),
        ) {
            item {
                BentoCard {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                    ) {
                        val currentTheme = preferences.resolvedThemeMode()
                        WizHabitThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = currentTheme == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                BentoCard {
                    Text("Calendar & Time", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("24-hour time format", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.use24HourFormat,
                            onCheckedChange = onUse24HourChange,
                        )
                    }
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    Text("First day of week", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xxs))
                    Row(horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs)) {
                        val firstDay = preferences.resolvedFirstDayOfWeek()
                        FilterChip(
                            selected = firstDay == DayOfWeek.MONDAY,
                            onClick = { onFirstDayOfWeekChange(DayOfWeek.MONDAY) },
                            label = { Text("Monday") },
                        )
                        FilterChip(
                            selected = firstDay == DayOfWeek.SUNDAY,
                            onClick = { onFirstDayOfWeekChange(DayOfWeek.SUNDAY) },
                            label = { Text("Sunday") },
                        )
                    }
                }
            }

            item {
                BentoCard {
                    Text("Daily Momentum Goal", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.xxs),
                    ) {
                        val currentGoal = preferences.resolvedDailyGoalType()
                        DailyGoalType.entries.forEach { goal ->
                            FilterChip(
                                selected = currentGoal == goal,
                                onClick = { onDailyGoalChange(goal) },
                                label = { Text(goal.label) },
                            )
                        }
                    }
                }
            }

            item {
                BentoCard {
                    Text("Reminders & Feedback", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Enable habit reminders", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.remindersEnabled,
                            onCheckedChange = onRemindersEnabledChange,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Default reminder time", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { showDefaultTimeDialog = true }) {
                            Text(defaultTimeFormatted)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Haptic feedback", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.hapticFeedbackEnabled,
                            onCheckedChange = onHapticChange,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Completion sound", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.soundEnabled,
                            onCheckedChange = onSoundChange,
                        )
                    }
                }
            }

            item {
                BentoCard {
                    Text("Local Backup & Restore", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Export or restore your habits, logs, schedules, streaks, and settings locally as a versioned JSON file.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                    ) {
                        WizHabitPrimaryButton(
                            text = "Export Backup",
                            onClick = {
                                exportLauncher.launch("wizhabit_backup_${LocalDate.now()}.json")
                            },
                            modifier = Modifier.weight(1f),
                        )
                        WizHabitSecondaryButton(
                            text = "Restore",
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                BentoCard {
                    Text("Legal & About", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    TextButton(
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Policy, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Privacy Policy", modifier = Modifier.weight(1f))
                    }
                    TextButton(
                        onClick = { showAboutDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("About WizHabit (v${BuildConfig.VERSION_NAME})", modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showDefaultTimeDialog) {
        val pickerState = rememberTimePickerState(
            initialHour = preferences.defaultReminderHour,
            initialMinute = preferences.defaultReminderMinute,
            is24Hour = preferences.use24HourFormat,
        )
        AlertDialog(
            onDismissRequest = { showDefaultTimeDialog = false },
            title = { Text("Default Reminder Time") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDefaultReminderTimeChange(pickerState.hour, pickerState.minute)
                        showDefaultTimeDialog = false
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDefaultTimeDialog = false }) { Text("Cancel") }
            },
        )
    }

    pendingRestore?.let { valid ->
        val p = valid.preview
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text("Restore Backup?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Backup created: ${p.createdAtIso}")
                    Text("App version: ${p.appVersionName}")
                    Text("Habits: ${p.habitCount} • Logs: ${p.logCount}")
                    Text("Achievements: ${p.achievementCount} • XP entries: ${p.xpTransactionCount}")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Restoring will replace all current local WizHabit data. Existing data is preserved if restore fails.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WizHabitTheme.colors.error,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val envelope = valid.envelope
                        pendingRestore = null
                        scope.launch {
                            runCatching {
                                backupManager.restoreFromEnvelope(envelope)
                            }.onSuccess {
                                notify("Backup restored successfully")
                            }.onFailure {
                                restoreError = "Restore failed. Your existing data was preserved."
                            }
                        }
                    },
                ) {
                    Text("Replace & Restore", color = WizHabitTheme.colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) { Text("Cancel") }
            },
        )
    }

    restoreError?.let { err ->
        AlertDialog(
            onDismissRequest = { restoreError = null },
            title = { Text("Backup Error") },
            text = { Text(err) },
            confirmButton = {
                TextButton(onClick = { restoreError = null }) { Text("OK") }
            },
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("WizHabit Privacy Policy") },
            text = {
                Text(
                    "WizHabit is 100% offline-first. All habits, logs, reminders, streaks, and preferences are stored locally on your device. WizHabit has no login, no ads, no analytics SDKs, and no cloud sync. Backups are exported only to a local location you choose.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About WizHabit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("WizHabit v${BuildConfig.VERSION_NAME}")
                    Text("Developed by Wizhy Studio")
                    Text("Philosophy: Small daily actions. Consistent progress. Meaningful rewards.")
                    Text("Contact / Feedback: support@wizhy.in")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            },
        )
    }
}
