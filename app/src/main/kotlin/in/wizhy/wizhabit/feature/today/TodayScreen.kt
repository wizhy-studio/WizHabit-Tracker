package `in`.wizhy.wizhabit.feature.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.CategoryPill
import `in`.wizhy.wizhabit.core.designsystem.components.CompletionSquircle
import `in`.wizhy.wizhabit.core.designsystem.components.EmptyStateCard
import `in`.wizhy.wizhabit.core.designsystem.components.ProgressRing
import `in`.wizhy.wizhabit.core.designsystem.components.StatBentoCard
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitNumericDisplayStyle
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.domain.model.Habit
import `in`.wizhy.wizhabit.domain.model.HabitCatalog
import `in`.wizhy.wizhabit.domain.model.TodayDashboardState
import `in`.wizhy.wizhabit.domain.model.TodayHabitItem
import `in`.wizhy.wizhabit.domain.model.TrackingType
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: TodayDashboardState,
    archivedHabits: List<Habit>,
    hapticFeedbackEnabled: Boolean = true,
    onToggleBinary: (String) -> Unit,
    onAddMeasurableIncrement: (String, Double) -> Unit,
    onUndoMeasurableEntry: (String) -> Unit,
    onMoveHabit: (String, Boolean) -> Unit,
    onRestoreArchived: (String) -> Unit,
    onHabitClick: (String) -> Unit,
    onAddHabitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val greeting = remember {
        val hour = LocalTime.now().hour
        when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
    val dateLabel = remember(state.date) {
        state.date.format(DateTimeFormatter.ofPattern("EEEE, MMM d"))
    }
    var reorderMode by rememberSaveable { mutableStateOf(false) }
    var showArchivedSheet by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val triggerHaptic = {
        if (hapticFeedbackEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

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
                        text = dateLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineLarge,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xxs)) {
                    if (archivedHabits.isNotEmpty()) {
                        IconButton(onClick = { showArchivedSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Archive,
                                contentDescription = "View archived habits",
                                tint = WizHabitTheme.colors.textSecondary,
                            )
                        }
                    }
                    if (state.dueHabits.size > 1) {
                        IconButton(onClick = { reorderMode = !reorderMode }) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = if (reorderMode) "Done reordering" else "Reorder habits",
                                tint = if (reorderMode) WizHabitTheme.colors.primary else WizHabitTheme.colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        if (state.scheduledCount > 0) {
            item {
                BentoCard(
                    containerColor = WizHabitTheme.colors.primaryContainer,
                    borderColor = WizHabitTheme.colors.primary.copy(alpha = 0.2f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Momentum Streak",
                                style = MaterialTheme.typography.labelLarge,
                                color = WizHabitTheme.colors.onPrimaryContainer,
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = state.currentDailyStreak.toString(),
                                    style = WizHabitNumericDisplayStyle,
                                    color = WizHabitTheme.colors.onPrimaryContainer,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "days",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WizHabitTheme.colors.onPrimaryContainer,
                                    modifier = Modifier.padding(bottom = 6.dp),
                                )
                            }
                            Text(
                                text = "Best: ${state.bestDailyStreak}d • +${state.todayXp} XP today",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WizHabitTheme.colors.onPrimaryContainer.copy(alpha = 0.85f),
                            )
                        }
                        ProgressRing(
                            progress = state.progressRatio,
                            size = 76.dp,
                            strokeWidth = 8.dp,
                            trackColor = WizHabitTheme.colors.surface.copy(alpha = 0.5f),
                            progressColor = WizHabitTheme.colors.accentLime,
                        ) {
                            Text(
                                text = "${state.completionPercentage}%",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = WizHabitTheme.colors.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
                ) {
                    StatBentoCard(
                        label = "Completed",
                        value = "${state.completedCount} / ${state.scheduledCount}",
                        subtitle = if (state.completedCount == state.scheduledCount) "All done today!" else "Keep going",
                        icon = Icons.Rounded.CheckCircle,
                        modifier = Modifier.weight(1f),
                    )
                    StatBentoCard(
                        label = "Today's XP",
                        value = "+${state.todayXp} XP",
                        subtitle = "Total: ${state.totalXp} XP",
                        icon = Icons.Rounded.Bolt,
                        accentColor = WizHabitTheme.colors.secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                AnimatedVisibility(
                    visible = state.isDailyGoalMet,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    BentoCard(
                        containerColor = WizHabitTheme.colors.accentLime.copy(alpha = 0.25f),
                        borderColor = WizHabitTheme.colors.accentLime,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = WizHabitTheme.colors.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = "Daily Goal Complete!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WizHabitTheme.colors.textPrimary,
                                )
                                Text(
                                    text = "Streak kept alive at ${state.currentDailyStreak}d • +${state.todayXp} XP earned today.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WizHabitTheme.colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        when {
            state.totalActiveOrPausedCount == 0 -> {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.RocketLaunch,
                        title = "Start Your First Habit",
                        description = "Small daily actions build lasting momentum. Create a binary or measurable habit to begin tracking.",
                        actionLabel = "Add Your First Habit",
                        onActionClick = onAddHabitClick,
                    )
                }
            }
            state.scheduledCount == 0 -> {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Bedtime,
                        title = "Rest Day",
                        description = "No habits are due today. Your active habits are paused or scheduled for another day.",
                        actionLabel = "Add Habit",
                        onActionClick = onAddHabitClick,
                    )
                }
            }
            else -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Today's Habits",
                            style = MaterialTheme.typography.titleLarge,
                            color = WizHabitTheme.colors.textPrimary,
                        )
                        if (reorderMode) {
                            TextButton(onClick = { reorderMode = false }) {
                                Text("Done")
                            }
                        }
                    }
                }

                itemsIndexed(state.dueHabits, key = { _, item -> item.habit.id }) { index, item ->
                    TodayHabitCard(
                        item = item,
                        reorderMode = reorderMode,
                        canMoveUp = index > 0,
                        canMoveDown = index < state.dueHabits.lastIndex,
                        onToggleBinary = {
                            triggerHaptic()
                            onToggleBinary(item.habit.id)
                        },
                        onAddIncrement = {
                            triggerHaptic()
                            onAddMeasurableIncrement(item.habit.id, item.habit.incrementValue)
                        },
                        onUndoLast = { onUndoMeasurableEntry(item.habit.id) },
                        onMoveUp = { onMoveHabit(item.habit.id, true) },
                        onMoveDown = { onMoveHabit(item.habit.id, false) },
                        onClick = { onHabitClick(item.habit.id) },
                    )
                }
            }
        }
    }

    if (showArchivedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showArchivedSheet = false },
            containerColor = WizHabitTheme.colors.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WizHabitSpacing.md, vertical = WizHabitSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
            ) {
                Text(
                    text = "Archived Habits",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                if (archivedHabits.isEmpty()) {
                    Text(
                        text = "No archived habits.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WizHabitTheme.colors.textSecondary,
                    )
                } else {
                    archivedHabits.forEach { habit ->
                        BentoCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = habit.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WizHabitTheme.colors.textPrimary,
                                    )
                                    Text(
                                        text = if (habit.trackingType == TrackingType.BINARY) "Binary" else "Target: ${HabitCatalog.formatQuantity(habit.targetValue)} ${habit.unit}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WizHabitTheme.colors.textSecondary,
                                    )
                                }
                                TextButton(onClick = { onRestoreArchived(habit.id) }) {
                                    Icon(Icons.Rounded.Unarchive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Restore")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.lg))
            }
        }
    }
}

@Composable
private fun TodayHabitCard(
    item: TodayHabitItem,
    reorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggleBinary: () -> Unit,
    onAddIncrement: () -> Unit,
    onUndoLast: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onClick: () -> Unit,
) {
    val habit = item.habit
    val accent = Color(habit.colorHex)
    BentoCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (habit.trackingType == TrackingType.BINARY) {
                CompletionSquircle(
                    completed = item.isCompleted,
                    onToggle = onToggleBinary,
                    habitName = habit.name,
                )
            } else {
                Surface(
                    shape = WizHabitRadius.md,
                    color = if (item.isCompleted) WizHabitTheme.colors.accentLime else accent.copy(alpha = 0.14f),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = HabitCatalog.iconForKey(habit.iconKey),
                            contentDescription = null,
                            tint = if (item.isCompleted) WizHabitTheme.colors.onAccentLime else accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(WizHabitSpacing.sm))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                ) {
                    item.category?.let { CategoryPill(label = it.name) }
                    item.periodProgress?.let { period ->
                        Text(
                            text = "${period.completedCount}/${period.targetCount} ${period.periodLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = if (period.isTargetMet) WizHabitTheme.colors.success else WizHabitTheme.colors.primary,
                        )
                    }
                    if (habit.trackingType == TrackingType.MEASURABLE) {
                        Text(
                            text = "${HabitCatalog.formatQuantity(item.currentProgress)} / ${HabitCatalog.formatQuantity(habit.targetValue)} ${habit.unit}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = WizHabitTheme.colors.textSecondary,
                        )
                    }
                }
                if (habit.trackingType == TrackingType.MEASURABLE) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { item.progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(WizHabitRadius.pill),
                        color = if (item.isCompleted) WizHabitTheme.colors.accentLime else accent,
                        trackColor = WizHabitTheme.colors.surfaceSubtle,
                    )
                }
            }

            if (reorderMode) {
                Row {
                    IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move ${habit.name} up")
                    }
                    IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move ${habit.name} down")
                    }
                }
            } else if (habit.trackingType == TrackingType.MEASURABLE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (item.currentProgress > 0.0) {
                        IconButton(onClick = onUndoLast, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "Undo last ${habit.name} entry",
                                tint = WizHabitTheme.colors.textSecondary,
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
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add ${HabitCatalog.formatQuantity(habit.incrementValue)} ${habit.unit}",
                                tint = if (item.isCompleted) WizHabitTheme.colors.onAccentLime else WizHabitTheme.colors.onPrimaryContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = HabitCatalog.formatQuantity(habit.incrementValue),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                color = if (item.isCompleted) WizHabitTheme.colors.onAccentLime else WizHabitTheme.colors.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
