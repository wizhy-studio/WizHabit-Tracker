package `in`.wizhy.wizhabit.feature.habits

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.components.WizHabitPrimaryButton
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.domain.model.Category
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitCatalog
import `in`.wizhy.wizhabit.domain.model.HabitSchedule
import `in`.wizhy.wizhabit.domain.model.ScheduleType
import `in`.wizhy.wizhabit.domain.model.TrackingType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditorSheet(
    existingHabit: Habit?,
    existingSchedule: HabitSchedule?,
    categories: List<Category>,
    onCreateCustomCategory: (String, (Category) -> Unit) -> Unit,
    onSave: (
        existingHabitId: String?,
        name: String,
        description: String,
        categoryId: String,
        iconKey: String,
        colorHex: Long,
        trackingType: TrackingType,
        targetValue: Double,
        unit: String,
        incrementValue: Double,
        startDate: LocalDate,
        endDate: LocalDate?,
        scheduleType: ScheduleType,
        daysOfWeekMask: Int,
        scheduleTargetCount: Int,
        intervalDays: Int,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by rememberSaveable { mutableStateOf(existingHabit?.name ?: "") }
    var description by rememberSaveable { mutableStateOf(existingHabit?.description ?: "") }
    var selectedCategoryId by rememberSaveable {
        mutableStateOf(existingHabit?.categoryId ?: categories.firstOrNull()?.id ?: "cat_health")
    }
    var selectedIconKey by rememberSaveable { mutableStateOf(existingHabit?.iconKey ?: "check") }
    var selectedColorHex by rememberSaveable {
        mutableLongStateOf(existingHabit?.colorHex ?: HabitCatalog.colorOptions.first())
    }
    var trackingType by rememberSaveable {
        mutableStateOf(existingHabit?.trackingType ?: TrackingType.BINARY)
    }
    var targetText by rememberSaveable {
        mutableStateOf(existingHabit?.let { HabitCatalog.formatQuantity(it.targetValue) } ?: "8")
    }
    var unitText by rememberSaveable { mutableStateOf(existingHabit?.unit ?: "glasses") }
    var incrementText by rememberSaveable {
        mutableStateOf(existingHabit?.let { HabitCatalog.formatQuantity(it.incrementValue) } ?: "1")
    }
    var startDate by rememberSaveable { mutableStateOf(existingHabit?.startDate ?: LocalDate.now()) }
    var endDate by rememberSaveable { mutableStateOf(existingHabit?.endDate) }
    var scheduleType by rememberSaveable {
        mutableStateOf(existingSchedule?.scheduleType ?: ScheduleType.DAILY)
    }
    var daysOfWeekMask by rememberSaveable {
        mutableIntStateOf(existingSchedule?.daysOfWeekMask ?: HabitSchedule.ALL_DAYS_MASK)
    }
    var scheduleTargetText by rememberSaveable {
        mutableStateOf((existingSchedule?.targetCount ?: 3).toString())
    }
    var intervalDaysText by rememberSaveable {
        mutableStateOf((existingSchedule?.intervalDays ?: 2).toString())
    }
    var nameError by remember { mutableStateOf<String?>(null) }
    var showCustomCategoryDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WizHabitTheme.colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WizHabitSpacing.lg, vertical = WizHabitSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.md),
        ) {
            Text(
                text = if (existingHabit == null) "New Habit" else "Edit Habit",
                style = MaterialTheme.typography.headlineMedium,
                color = WizHabitTheme.colors.textPrimary,
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = { Text("Habit Name *") },
                placeholder = { Text("e.g., Drink Water, Read 20 Pages") },
                isError = nameError != null,
                supportingText = nameError?.let { err -> { Text(err) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                placeholder = { Text("Why this habit matters to you") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            Column {
                Text(
                    text = "Tracking Type",
                    style = MaterialTheme.typography.labelLarge,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                ) {
                    FilterChip(
                        selected = trackingType == TrackingType.BINARY,
                        onClick = { trackingType = TrackingType.BINARY },
                        label = { Text("Binary (Done / Not Done)") },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = trackingType == TrackingType.MEASURABLE,
                        onClick = { trackingType = TrackingType.MEASURABLE },
                        label = { Text("Measurable Target") },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (existingHabit != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Historical completion logs are preserved if you update target or tracking type.",
                        style = MaterialTheme.typography.labelSmall,
                        color = WizHabitTheme.colors.textMuted,
                    )
                }
            }

            if (trackingType == TrackingType.MEASURABLE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                ) {
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it },
                        label = { Text("Target") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = unitText,
                        onValueChange = { unitText = it },
                        label = { Text("Unit") },
                        placeholder = { Text("glasses") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f),
                    )
                    OutlinedTextField(
                        value = incrementText,
                        onValueChange = { incrementText = it },
                        label = { Text("Step +") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.9f),
                    )
                }
            }

            Column {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.xxs),
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategoryId == category.id,
                            onClick = { selectedCategoryId = category.id },
                            label = { Text(category.name) },
                        )
                    }
                    FilterChip(
                        selected = false,
                        onClick = { showCustomCategoryDialog = true },
                        label = { Text("+ Custom") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                    )
                }
            }

            Column {
                Text(
                    text = "Icon & Color",
                    style = MaterialTheme.typography.labelLarge,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                ) {
                    HabitCatalog.iconOptions.forEach { (key, icon) ->
                        val isSelected = selectedIconKey == key
                        Surface(
                            onClick = { selectedIconKey = key },
                            shape = WizHabitRadius.md,
                            color = if (isSelected) WizHabitTheme.colors.primaryContainer else WizHabitTheme.colors.surfaceSubtle,
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) WizHabitTheme.colors.primary else WizHabitTheme.colors.border,
                            ),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = key,
                                    tint = if (isSelected) WizHabitTheme.colors.primary else WizHabitTheme.colors.textSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm)) {
                    HabitCatalog.colorOptions.forEach { hex ->
                        val isSelected = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .clickable { selectedColorHex = hex },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected color",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Column {
                Text(
                    text = "Schedule",
                    style = MaterialTheme.typography.labelLarge,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.xxs),
                ) {
                    ScheduleType.entries.forEach { type ->
                        FilterChip(
                            selected = scheduleType == type,
                            onClick = { scheduleType = type },
                            label = { Text(type.label) },
                        )
                    }
                }
                if (scheduleType == ScheduleType.WEEKDAYS || scheduleType == ScheduleType.CUSTOM) {
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        DayOfWeek.entries.forEach { day ->
                            val bit = 1 shl (day.value - 1)
                            val selected = (daysOfWeekMask and bit) != 0
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val nextMask = daysOfWeekMask xor bit
                                    if (nextMask != 0) daysOfWeekMask = nextMask
                                },
                                label = {
                                    Text(day.getDisplayName(TextStyle.NARROW, Locale.getDefault()))
                                },
                            )
                        }
                    }
                } else if (scheduleType == ScheduleType.TIMES_PER_WEEK || scheduleType == ScheduleType.TIMES_PER_MONTH) {
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    OutlinedTextField(
                        value = scheduleTargetText,
                        onValueChange = { scheduleTargetText = it },
                        label = {
                            Text(
                                if (scheduleType == ScheduleType.TIMES_PER_WEEK) "Times per week" else "Times per month",
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else if (scheduleType == ScheduleType.EVERY_N_DAYS) {
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    OutlinedTextField(
                        value = intervalDaysText,
                        onValueChange = { intervalDaysText = it },
                        label = { Text("Repeat every N days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Column {
                Text(
                    text = "Active Window",
                    style = MaterialTheme.typography.labelLarge,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs)) {
                    FilterChip(
                        selected = startDate == LocalDate.now(),
                        onClick = { startDate = LocalDate.now() },
                        label = { Text("Starts Today") },
                    )
                    FilterChip(
                        selected = endDate == null,
                        onClick = { endDate = null },
                        label = { Text("No End Date") },
                    )
                    FilterChip(
                        selected = endDate != null,
                        onClick = { endDate = startDate.plusDays(30) },
                        label = { Text("30-Day Goal") },
                    )
                }
            }

            WizHabitPrimaryButton(
                text = if (existingHabit == null) "Create Habit" else "Save Changes",
                onClick = {
                    if (name.trim().isEmpty()) {
                        nameError = "Please enter a habit name"
                        return@WizHabitPrimaryButton
                    }
                    val target = targetText.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
                    val increment = incrementText.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
                    val scheduleTarget = scheduleTargetText.toIntOrNull()?.coerceAtLeast(1) ?: 3
                    val intervalDays = intervalDaysText.toIntOrNull()?.coerceAtLeast(1) ?: 2
                    onSave(
                        existingHabit?.id,
                        name,
                        description,
                        selectedCategoryId,
                        selectedIconKey,
                        selectedColorHex,
                        trackingType,
                        target,
                        unitText,
                        increment,
                        startDate,
                        endDate,
                        scheduleType,
                        daysOfWeekMask,
                        scheduleTarget,
                        intervalDays,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(WizHabitSpacing.lg))
        }
    }

    if (showCustomCategoryDialog) {
        var customName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCustomCategoryDialog = false },
            title = { Text("New Category") },
            text = {
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (customName.trim().isNotEmpty()) {
                            onCreateCustomCategory(customName.trim()) { created ->
                                selectedCategoryId = created.id
                            }
                            showCustomCategoryDialog = false
                        }
                    },
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomCategoryDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}
