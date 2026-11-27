package `in`.wizhy.wizhabit.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.CategoryPill
import `in`.wizhy.wizhabit.core.designsystem.components.EmptyStateCard
import `in`.wizhy.wizhabit.core.designsystem.components.StatBentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.StreakCounterBadge
import `in`.wizhy.wizhabit.core.designsystem.components.WeeklyBarChartPreview
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme
import `in`.wizhy.wizhabit.domain.calculation.StatsDashboardData
import `in`.wizhy.wizhabit.domain.calculation.StatsTimeframe

@Composable
fun StatsScreen(
    state: StatsDashboardData,
    onHabitClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var timeframe by rememberSaveable { mutableStateOf(StatsTimeframe.WEEKLY) }
    val activeBars = when (timeframe) {
        StatsTimeframe.WEEKLY -> state.weeklyBars
        StatsTimeframe.MONTHLY -> state.monthlyBars
        StatsTimeframe.YEARLY -> state.yearlyBars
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
            Column {
                Text(
                    text = "Insights & Analytics",
                    style = MaterialTheme.typography.labelLarge,
                    color = WizHabitTheme.colors.textSecondary,
                )
                Text(
                    text = "Your Progress",
                    style = MaterialTheme.typography.headlineLarge,
                    color = WizHabitTheme.colors.textPrimary,
                )
            }
        }

        if (state.habitAnalytics.isEmpty() && state.totalCompletions == 0) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AutoGraph,
                    title = "No Analytics Yet",
                    description = "Create habits and log check-ins to unlock completion trends, category breakdowns, and streak insights.",
                )
            }
            return@LazyColumn
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
            ) {
                StatBentoCard(
                    label = "Completion Rate",
                    value = "${state.overallCompletionPercent}%",
                    subtitle = "Across active habits",
                    icon = Icons.Rounded.AutoGraph,
                    modifier = Modifier.weight(1f),
                )
                StatBentoCard(
                    label = "Daily Streak",
                    value = "${state.currentDailyStreak}d",
                    subtitle = "Best: ${state.bestDailyStreak}d",
                    icon = Icons.Rounded.LocalFireDepartment,
                    accentColor = WizHabitTheme.colors.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
            ) {
                StatBentoCard(
                    label = "Total Check-ins",
                    value = state.totalCompletions.toString(),
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f),
                )
                StatBentoCard(
                    label = "Total XP",
                    value = state.totalXp.toString(),
                    subtitle = "Level ${state.levelProgress.level}",
                    icon = Icons.Rounded.Bolt,
                    accentColor = WizHabitTheme.colors.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            BentoCard {
                Text(
                    text = "Consistency Trend",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                ) {
                    StatsTimeframe.entries.forEach { tf ->
                        FilterChip(
                            selected = timeframe == tf,
                            onClick = { timeframe = tf },
                            label = { Text(tf.label) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.md))
                if (activeBars.isNotEmpty()) {
                    WeeklyBarChartPreview(
                        dayLabels = activeBars.map { it.label },
                        completionRatios = activeBars.map { it.completionRatio },
                    )
                }
            }
        }

        if (state.mostConsistentHabit != null) {
            item {
                BentoCard(containerColor = WizHabitTheme.colors.surfaceSubtle) {
                    Text(
                        text = "Consistency Highlights",
                        style = MaterialTheme.typography.titleMedium,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                    Text(
                        text = "Most consistent: ${state.mostConsistentHabit.habit.name} (${state.mostConsistentHabit.streak.completionRatePercent}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WizHabitTheme.colors.success,
                    )
                    state.leastConsistentHabit?.let { least ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Needs focus: ${least.habit.name} (${least.streak.completionRatePercent}%)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WizHabitTheme.colors.secondary,
                        )
                    }
                }
            }
        }

        if (state.categoryStats.isNotEmpty()) {
            item {
                BentoCard {
                    Text(
                        text = "Category Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        color = WizHabitTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WizHabitSpacing.sm))
                    Column(verticalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm)) {
                        state.categoryStats.forEach { cat ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = cat.categoryName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WizHabitTheme.colors.textPrimary,
                                    )
                                    Text(
                                        text = "${cat.completionPercent}% • ${cat.completedCount} done",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WizHabitTheme.colors.textSecondary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (cat.completionPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(WizHabitRadius.pill),
                                    color = WizHabitTheme.colors.primary,
                                    trackColor = WizHabitTheme.colors.surfaceSubtle,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.habitAnalytics.isNotEmpty()) {
            item {
                Text(
                    text = "Habit Breakdown",
                    style = MaterialTheme.typography.titleLarge,
                    color = WizHabitTheme.colors.textPrimary,
                )
            }
            items(state.habitAnalytics, key = { it.habit.id }) { item ->
                BentoCard(onClick = { onHabitClick(item.habit.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.habit.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = WizHabitTheme.colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CategoryPill(label = item.categoryName)
                                Text(
                                    text = "${item.streak.completionRatePercent}% • Best ${item.streak.bestStreak}d • ${item.streak.totalCompletions} total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WizHabitTheme.colors.textSecondary,
                                )
                            }
                        }
                        StreakCounterBadge(streakDays = item.streak.currentStreak)
                    }
                }
            }
        }
    }
}
