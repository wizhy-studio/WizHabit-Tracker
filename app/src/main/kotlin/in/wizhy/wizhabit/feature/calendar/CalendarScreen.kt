package `in`.wizhy.wizhabit.feature.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.CalendarDayCell
import `in`.wizhy.wizhabit.core.designsystem.components.CategoryPill
import `in`.wizhy.wizhabit.core.designsystem.components.CompletionSquircle
import `in`.wizhy.wizhabit.core.designsystem.components.HeatmapCell
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.data.repository.CalendarDayHabitItem
import `in`.wizhy.wizhabit.data.repository.CalendarScreenData
import `in`.wizhy.wizhabit.domain.model.DayStatus
import `in`.wizhy.wizhabit.domain.model.HabitCatalog
import `in`.wizhy.wizhabit.domain.model.TrackingType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    state: CalendarScreenData,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onToggleBinary: (String) -> Unit,
    onAddMeasurableIncrement: (String, Double) -> Unit,
    onUndoMeasurableEntry: (String) -> Unit,
    onHabitClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val monthTitle = remember(state.yearMonth) {
        state.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    }
    val selectedDateTitle = remember(state.selectedDate) {
        state.selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))
    }
    val isCurrentMonth = state.yearMonth == YearMonth.from(state.today)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = WizHabitSpacing.screenHorizontal,
            end = WizHabitSpacing.screenHorizontal,
            top = WizHabitSpacing.md,
            bottom = WizHabitSpacing.bottomBarClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.md),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Calendar & History",
                        style = MaterialTheme.typography.labelLarge,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isCurrentMonth) {
                        TextButton(onClick = onJumpToToday) {
                            Text("Today")
                        }
                    }
                    IconButton(onClick = onPreviousMonth) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                        )
                    }
                    IconButton(onClick = onNextMonth) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next month",
                        )
                    }
                }
            }
        }

        item {
            BentoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val headers = if (firstDayOfWeek == DayOfWeek.SUNDAY) {
                        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    } else {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    }
                    headers.forEach { day ->
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = WizHabitTheme.colors.textMuted,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))

                state.monthGrid.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        row.forEach { cell ->
                            CalendarDayCell(
                                dayNumber = cell.date?.dayOfMonth,
                                isToday = cell.isToday,
                                isSelected = cell.isSelected,
                                hasCompletion = cell.hasCompletion,
                                onClick = { cell.date?.let(onSelectDate) },
                            )
                        }
                    }
                    if (idx < state.monthGrid.lastIndex) {
                        Spacer(modifier = Modifier.height(WizHabitSpacing.xxs))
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
                    Text(
                        text = "${state.yearMonth.year} Activity Heatmap",
                        style = MaterialTheme.typography.titleMedium,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                    Text(
                        text = "${state.yearTotalCompletions} check-ins",
                        style = MaterialTheme.typography.labelMedium,
                        color = WizHabitTheme.colors.primary,
                    )
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    state.yearlyHeatmap.forEach { week ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            week.forEach { cell ->
                                HeatmapCell(
                                    level = cell.intensityLevel,
                                    size = 13.dp,
                                    description = "${cell.date}: ${cell.completedCount} completed",
                                    modifier = Modifier.clickable {
                                        if (cell.date.year == state.yearMonth.year) {
                                            onSelectDate(cell.date)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Less", style = MaterialTheme.typography.labelSmall, color = WizHabitTheme.colors.textMuted)
                    Spacer(modifier = Modifier.width(6.dp))
                    (0..4).forEach { lvl ->
                        HeatmapCell(level = lvl, size = 11.dp)
                        Spacer(modifier = Modifier.width(3.dp))
                    }
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("More", style = MaterialTheme.typography.labelSmall, color = WizHabitTheme.colors.textMuted)
                }
            }
        }

        item {
            BentoCard(containerColor = WizHabitTheme.colors.surfaceSubtle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = selectedDateTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = WizHabitTheme.colors.textPrimary,
                        )
                        Text(
                            text = "${state.selectedDayHabits.count { it.isCompleted }} of ${state.selectedDayHabits.size} completed • +${state.selectedDateXp} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = WizHabitTheme.colors.textSecondary,
                        )
                    }
                    if (!state.isEditable) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Future date locked",
                                tint = WizHabitTheme.colors.textMuted,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Future",
                                style = MaterialTheme.typography.labelMedium,
                                color = WizHabitTheme.colors.textMuted,
                            )
                        }
                    }
                }
            }
        }

        if (state.selectedDayHabits.isEmpty()) {
            item {
                BentoCard {
                    Text(
                        text = "No habits scheduled or logged on this date.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                }
            }
        } else {
            items(state.selectedDayHabits, key = { it.habit.id }) { item ->
                CalendarHistoryHabitRow(
                    item = item,
                    isEditable = state.isEditable,
                    onToggleBinary = { onToggleBinary(item.habit.id) },
                    onAddIncrement = { onAddMeasurableIncrement(item.habit.id, item.habit.incrementValue) },
                    onUndoLast = { onUndoMeasurableEntry(item.habit.id) },
                    onClick = { onHabitClick(item.habit.id) },
                )
            }
        }
    }
}

@Composable
private fun CalendarHistoryHabitRow(
    item: CalendarDayHabitItem,
    isEditable: Boolean,
    onToggleBinary: () -> Unit,
    onAddIncrement: () -> Unit,
    onUndoLast: () -> Unit,
    onClick: () -> Unit,
) {
    val habit = item.habit
    val statusLabel = when (item.status) {
        DayStatus.COMPLETED -> "Completed"
        DayStatus.SCHEDULED -> "Due"
        DayStatus.MISSED -> "Missed"
        DayStatus.REST_DAY -> "Rest day"
        DayStatus.FUTURE -> "Scheduled"
    }

    BentoCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (habit.trackingType == TrackingType.BINARY && isEditable) {
                CompletionSquircle(
                    completed = item.isCompleted,
                    onToggle = onToggleBinary,
                    habitName = habit.name,
                )
                Spacer(modifier = Modifier.width(WizHabitSpacing.sm))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item.category?.let { CategoryPill(label = it.name) }
                    Text(
                        text = if (habit.trackingType == TrackingType.MEASURABLE) {
                            "${HabitCatalog.formatQuantity(item.currentProgress)} / ${HabitCatalog.formatQuantity(habit.targetValue)} ${habit.unit} • $statusLabel"
                        } else {
                            statusLabel
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.isCompleted) WizHabitTheme.colors.success else WizHabitTheme.colors.textSecondary,
                    )
                }
            }

            if (isEditable && habit.trackingType == TrackingType.MEASURABLE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (item.currentProgress > 0.0) {
                        IconButton(onClick = onUndoLast, modifier = Modifier.size(38.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "Undo",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Surface(
                        onClick = onAddIncrement,
                        enabled = !item.isCompleted,
                        shape = WizHabitRadius.md,
                        color = if (item.isCompleted) WizHabitTheme.colors.accentLime else WizHabitTheme.colors.primaryContainer,
                        border = BorderStroke(1.dp, WizHabitTheme.colors.border),
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add progress",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
