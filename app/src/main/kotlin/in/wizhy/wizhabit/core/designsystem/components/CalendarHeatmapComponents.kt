package `in`.wizhy.wizhabit.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme

@Composable
fun CalendarDayCell(
    dayNumber: Int?,
    isToday: Boolean,
    isSelected: Boolean,
    hasCompletion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (dayNumber == null) {
        Box(modifier = modifier.size(40.dp))
        return
    }

    val containerColor = when {
        isSelected -> WizHabitTheme.colors.primary
        isToday -> WizHabitTheme.colors.primaryContainer
        else -> WizHabitTheme.colors.surface
    }
    val textColor = when {
        isSelected -> WizHabitTheme.colors.onPrimary
        isToday -> WizHabitTheme.colors.onPrimaryContainer
        else -> WizHabitTheme.colors.textPrimary
    }

    Surface(
        modifier = modifier
            .size(width = 42.dp, height = 48.dp)
            .clip(WizHabitRadius.sm)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Day $dayNumber" +
                    (if (isToday) ", Today" else "") +
                    (if (hasCompletion) ", Has activity" else "")
            },
        shape = WizHabitRadius.sm,
        color = containerColor,
        border = if (isToday && !isSelected) BorderStroke(1.dp, WizHabitTheme.colors.primary) else null,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                color = textColor,
            )
            if (hasCompletion) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) WizHabitTheme.colors.accentLime else WizHabitTheme.colors.primary,
                        ),
                )
            }
        }
    }
}

@Composable
fun HeatmapCell(
    level: Int,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    description: String = "Activity level $level",
) {
    val color = when (level.coerceIn(0, 4)) {
        0 -> WizHabitTheme.colors.heatmapLevel0
        1 -> WizHabitTheme.colors.heatmapLevel1
        2 -> WizHabitTheme.colors.heatmapLevel2
        3 -> WizHabitTheme.colors.heatmapLevel3
        else -> WizHabitTheme.colors.heatmapLevel4
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(WizHabitRadius.sm)
            .background(color)
            .semantics { contentDescription = description },
    )
}

@Composable
fun WeeklyBarChartPreview(
    dayLabels: List<String>,
    completionRatios: List<Float>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        dayLabels.zip(completionRatios).forEach { (label, ratio) ->
            val clamped = ratio.coerceIn(0.08f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 22.dp, height = 72.dp)
                        .clip(WizHabitRadius.sm)
                        .background(WizHabitTheme.colors.surfaceSubtle),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((72 * clamped).dp)
                            .clip(WizHabitRadius.sm)
                            .background(
                                if (ratio >= 0.8f) WizHabitTheme.colors.accentLime
                                else WizHabitTheme.colors.primary,
                            ),
                    )
                }
                Spacer(modifier = Modifier.height(WizHabitSpacing.xs))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = WizHabitTheme.colors.textSecondary,
                )
            }
        }
    }
}
