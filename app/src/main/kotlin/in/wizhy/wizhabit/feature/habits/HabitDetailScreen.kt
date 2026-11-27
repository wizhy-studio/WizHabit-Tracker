package `in`.wizhy.wizhabit.feature.habits

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.CategoryPill
import `in`.wizhy.wizhabit.core.designsystem.components.StatBentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitPrimaryButton
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitSecondaryButton
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.core.notifications.ReminderNotificationHelper
import `in`.wizhy.wizhabit.domain.model.HabitCatalog
import `in`.wizhy.wizhabit.domain.model.HabitDetailData
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import `in`.wizhy.wizhabit.domain.model.TrackingType
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitDetailScreen(
    detail: HabitDetailData?,
    use24HourFormat: Boolean = false,
    defaultReminderHour: Int = 8,
    defaultReminderMinute: Int = 0,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onToggleBinary: () -> Unit,
    onAddMeasurableIncrement: (Double) -> Unit,
    onUndoLastEntry: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: (deleteHistory: Boolean) -> Unit,
    onAddReminder: (hour: Int, minute: Int, daysMask: Int, message: String) -> Unit,
    onToggleReminder: (reminderId: String) -> Unit,
    onDeleteReminder: (reminderId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteHistoryChecked by remember { mutableStateOf(false) }
    var showAddReminderDialog by remember { mutableStateOf(false) }
    var showPermissionRationale by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        // Whether granted or denied, allow configuring reminder without blocking the user
        showAddReminderDialog = true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WizHabitTheme.colors.background,
        topBar = {
            TopAppBar(
                title = { Text(detail?.habit?.name ?: "Habit Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (detail != null) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit habit")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WizHabitTheme.colors.background,
                ),
            )
        },
    ) { innerPadding ->
        if (detail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text("Habit not found.", color = WizHabitTheme.colors.textSecondary)
            }
            return@Scaffold
        }

        val habit = detail.habit
        val accent = Color(habit.colorHex)
        val todayProgress = detail.todayLog?.progressValue ?: 0.0
        val isCompletedToday = detail.todayLog?.isCompleted == true
        val scheduleSummary = detail.schedule?.let { formatScheduleSummary(it) } ?: "Every day"

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(WizHabitSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.md),
        ) {
            item {
                BentoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = WizHabitRadius.md,
                            color = accent.copy(alpha = 0.15f),
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = HabitCatalog.iconForKey(habit.iconKey),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(WizHabitSpacing.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = habit.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = WizHabitTheme.colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs)) {
                                detail.category?.let { CategoryPill(label = it.name) }
                                if (habit.isPaused) CategoryPill(label = "Paused")
                                if (habit.isArchived) CategoryPill(label = "Archived")
                            }
                        }
                    }
                    if (habit.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                        Text(
                            text = habit.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WizHabitTheme.colors.textSecondary,
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
                ) {
                    StatBentoCard(
                        label = "Current Streak",
                        value = "${detail.streakResult?.currentStreak ?: 0}d",
                        subtitle = "Best: ${detail.streakResult?.bestStreak ?: 0}d",
                        icon = Icons.Rounded.CheckCircle,
                        modifier = Modifier.weight(1f),
                    )
                    StatBentoCard(
                        label = "Consistency",
                        value = "${detail.streakResult?.completionRatePercent ?: 0}%",
                        subtitle = "$scheduleSummary • ${detail.totalCompletions} done",
                        icon = Icons.Rounded.CalendarToday,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                BentoCard {
                    Text(
                        text = "Today's Progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                    if (habit.trackingType == TrackingType.BINARY) {
                        WizHabitPrimaryButton(
                            text = if (isCompletedToday) "Completed Today (Tap to Undo)" else "Mark Complete Today",
                            onClick = onToggleBinary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        val ratio = (todayProgress / habit.targetValue.coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
                        Text(
                            text = "${HabitCatalog.formatQuantity(todayProgress)} / ${HabitCatalog.formatQuantity(habit.targetValue)} ${habit.unit}",
                            style = MaterialTheme.typography.titleLarge,
                            color = WizHabitTheme.colors.primary,
                        )
                        Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(WizHabitRadius.pill),
                            color = if (isCompletedToday) WizHabitTheme.colors.accentLime else accent,
                            trackColor = WizHabitTheme.colors.surfaceSubtle,
                        )
                        Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                        Row(horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs)) {
                            WizHabitPrimaryButton(
                                text = "+${HabitCatalog.formatQuantity(habit.incrementValue)} ${habit.unit}",
                                onClick = { onAddMeasurableIncrement(habit.incrementValue) },
                                enabled = !isCompletedToday,
                                modifier = Modifier.weight(1f),
                            )
                            if (detail.todayEntries.isNotEmpty()) {
                                WizHabitSecondaryButton(
                                    text = "Undo",
                                    onClick = onUndoLastEntry,
                                )
                            }
                        }
                    }
                }
            }

            item {
                BentoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = WizHabitTheme.colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(WizHabitSpacing.xs))
                            Text(
                                text = "Reminders",
                                style = MaterialTheme.typography.titleMedium,
                                color = WizHabitTheme.colors.textPrimary,
                            )
                        }
                        TextButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !ReminderNotificationHelper.hasNotificationPermission(context)
                                ) {
                                    showPermissionRationale = true
                                } else {
                                    showAddReminderDialog = true
                                }
                            },
                        ) {
                            Icon(Icons.Rounded.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add")
                        }
                    }

                    if (detail.reminders.isEmpty()) {
                        Text(
                            text = "No reminders set. Add a custom reminder to stay consistent.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WizHabitTheme.colors.textSecondary,
                        )
                    } else {
                        Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                        Column(verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs)) {
                            detail.reminders.forEach { reminder ->
                                val timeText = LocalTime.of(reminder.hour, reminder.minute)
                                    .format(DateTimeFormatter.ofPattern(if (use24HourFormat) "HH:mm" else "h:mm a"))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = timeText,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = WizHabitTheme.colors.textPrimary,
                                        )
                                        Text(
                                            text = reminder.message.ifBlank { formatDaysMask(reminder.daysOfWeekMask) },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = WizHabitTheme.colors.textSecondary,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = reminder.isEnabled,
                                            onCheckedChange = { onToggleReminder(reminder.id) },
                                        )
                                        IconButton(onClick = { onDeleteReminder(reminder.id) }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete reminder",
                                                tint = WizHabitTheme.colors.textSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                BentoCard {
                    Text(
                        text = "Manage Habit",
                        style = MaterialTheme.typography.titleMedium,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                    ) {
                        WizHabitSecondaryButton(
                            text = if (habit.isPaused) "Resume" else "Pause",
                            onClick = onTogglePause,
                            modifier = Modifier.weight(1f),
                        )
                        WizHabitSecondaryButton(
                            text = if (habit.isArchived) "Restore" else "Archive",
                            onClick = onToggleArchive,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    TextButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = WizHabitTheme.colors.error,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Habit", color = WizHabitTheme.colors.error)
                    }
                }
            }

            if (detail.recentLogs.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Logs",
                        style = MaterialTheme.typography.titleMedium,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                }
                items(detail.recentLogs, key = { it.id }) { log ->
                    BentoCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = log.date.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WizHabitTheme.colors.textPrimary,
                            )
                            Text(
                                text = if (log.isCompleted) "Completed" else "${HabitCatalog.formatQuantity(log.progressValue)} / ${HabitCatalog.formatQuantity(log.targetSnapshot)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (log.isCompleted) WizHabitTheme.colors.success else WizHabitTheme.colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text("Allow Habit Reminders?") },
            text = {
                Text(
                    "WizHabit uses local notifications to remind you at your chosen times. You can still create or disable reminders anytime even if you skip.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionRationale = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            showAddReminderDialog = true
                        }
                    },
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPermissionRationale = false
                        showAddReminderDialog = true
                    },
                ) {
                    Text("Not Now")
                }
            },
        )
    }

    if (showAddReminderDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = defaultReminderHour.coerceIn(0, 23),
            initialMinute = defaultReminderMinute.coerceIn(0, 59),
            is24Hour = use24HourFormat,
        )
        var selectedMask by remember { mutableIntStateOf(HabitSchedule.ALL_DAYS_MASK) }
        var messageText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddReminderDialog = false },
            title = { Text("New Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm)) {
                    TimePicker(state = timePickerState)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DayOfWeek.entries.forEach { day ->
                            val bit = 1 shl (day.value - 1)
                            val selected = (selectedMask and bit) != 0
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val next = selectedMask xor bit
                                    if (next != 0) selectedMask = next
                                },
                                label = {
                                    Text(day.getDisplayName(TextStyle.NARROW, Locale.getDefault()))
                                },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Reminder message (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddReminder(
                            timePickerState.hour,
                            timePickerState.minute,
                            selectedMask,
                            messageText,
                        )
                        showAddReminderDialog = false
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddReminderDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Habit?") },
            text = {
                Column {
                    Text("This removes the habit from your active list.")
                    Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = deleteHistoryChecked,
                            onCheckedChange = { deleteHistoryChecked = it },
                        )
                        Text(
                            text = "Also delete associated completion history",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(deleteHistoryChecked)
                    },
                ) {
                    Text("Delete", color = WizHabitTheme.colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

private fun formatScheduleSummary(schedule: HabitSchedule): String {
    return when (schedule.scheduleType) {
        ScheduleType.DAILY -> "Daily"
        ScheduleType.WEEKDAYS -> formatDaysMask(schedule.daysOfWeekMask)
        ScheduleType.TIMES_PER_WEEK -> "${schedule.targetCount}x / week"
        ScheduleType.TIMES_PER_MONTH -> "${schedule.targetCount}x / month"
        ScheduleType.EVERY_N_DAYS -> "Every ${schedule.intervalDays}d"
        ScheduleType.CUSTOM -> formatDaysMask(schedule.daysOfWeekMask)
    }
}

private fun formatDaysMask(mask: Int): String {
    if (mask == HabitSchedule.ALL_DAYS_MASK) return "Every day"
    return DayOfWeek.entries
        .filter { (mask and (1 shl (it.value - 1))) != 0 }
        .joinToString(", ") { it.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
}
