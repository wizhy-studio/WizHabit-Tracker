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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import `in`.wizhy.wizhabit.core.designsystem.components.BentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.CategoryPill
import `in`.wizhy.wizhabit.core.designsystem.components.StatBentoCard
import `in`.wizhy.wizhabit.core.designsystem.components.WeeklyBarChartPreview
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme

@Composable
fun StatsPlaceholderScreen(
    modifier: Modifier = Modifier,
) {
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
                CategoryPill(label = "Phase 5 Target")
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WizHabitSpacing.sm),
            ) {
                StatBentoCard(
                    label = "Completion Rate",
                    value = "84%",
                    subtitle = "Sample preview",
                    icon = Icons.Rounded.AutoGraph,
                    modifier = Modifier.weight(1f),
                )
                StatBentoCard(
                    label = "Best Streak",
                    value = "21d",
                    subtitle = "Sample preview",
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
                    value = "128",
                    subtitle = "Sample preview",
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f),
                )
                StatBentoCard(
                    label = "Total XP",
                    value = "1,420",
                    subtitle = "Level 4",
                    icon = Icons.Rounded.Bolt,
                    accentColor = WizHabitTheme.colors.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            BentoCard {
                Text(
                    text = "Weekly Consistency (Preview)",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.md))
                WeeklyBarChartPreview(
                    dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                    completionRatios = listOf(0.8f, 1.0f, 0.6f, 0.9f, 1.0f, 0.5f, 0.75f),
                )
            }
        }

        item {
            BentoCard(containerColor = WizHabitTheme.colors.surfaceSubtle) {
                Text(
                    text = "Category Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = WizHabitTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Text(
                    text = "Real weekly, monthly, yearly, and per-category analytics derived from Room history will activate in Phase 5.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WizHabitTheme.colors.textSecondary,
                )
            }
        }
    }
}
