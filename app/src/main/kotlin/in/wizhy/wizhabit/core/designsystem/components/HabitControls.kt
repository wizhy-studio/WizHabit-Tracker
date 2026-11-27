package `in`.wizhy.wizhabit.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitRadius
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitSpacing
import `in`.wizhy.wizhabit.core.designsystem.theme.WizHabitTheme

@Composable
fun CompletionSquircle(
    completed: Boolean,
    onToggle: () -> Unit,
    habitName: String,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (completed) 1.0f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "completion_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = if (completed) WizHabitTheme.colors.accentLime else WizHabitTheme.colors.surfaceSubtle,
        animationSpec = tween(durationMillis = 180),
        label = "completion_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (completed) WizHabitTheme.colors.accentLime else WizHabitTheme.colors.border,
        animationSpec = tween(durationMillis = 180),
        label = "completion_border",
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(WizHabitRadius.md)
            .clickable(
                role = Role.Checkbox,
                onClick = onToggle,
            )
            .semantics {
                contentDescription = if (completed) "Mark $habitName incomplete" else "Mark $habitName complete"
                stateDescription = if (completed) "Completed" else "Not completed"
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .size(36.dp)
                .scale(scale),
            shape = WizHabitRadius.sm,
            color = bgColor,
            border = BorderStroke(1.5.dp, borderColor),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (completed) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = WizHabitTheme.colors.onAccentLime,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    strokeWidth: Dp = 7.dp,
    trackColor: Color = WizHabitTheme.colors.surfaceSubtle,
    progressColor: Color = WizHabitTheme.colors.accentLime,
    centerContent: @Composable () -> Unit = {},
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "progress_ring",
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        centerContent()
    }
}

@Composable
fun StreakCounterBadge(
    streakDays: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = WizHabitTheme.colors.secondaryContainer,
    contentColor: Color = WizHabitTheme.colors.onSecondaryContainer,
) {
    Surface(
        modifier = modifier,
        shape = WizHabitRadius.pill,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = WizHabitTheme.colors.secondary,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${streakDays}d",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = contentColor,
            )
        }
    }
}

@Composable
fun CategoryPill(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = WizHabitTheme.colors.primaryContainer,
    contentColor: Color = WizHabitTheme.colors.onPrimaryContainer,
) {
    Surface(
        modifier = modifier,
        shape = WizHabitRadius.pill,
        color = containerColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = WizHabitSpacing.xs, vertical = 3.dp),
        )
    }
}

@Composable
fun AchievementBadgeChip(
    title: String,
    icon: ImageVector,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (unlocked) WizHabitTheme.colors.primaryContainer else WizHabitTheme.colors.surfaceSubtle
    val fgColor = if (unlocked) WizHabitTheme.colors.onPrimaryContainer else WizHabitTheme.colors.textMuted

    Surface(
        modifier = modifier,
        shape = WizHabitRadius.md,
        color = bgColor,
        border = BorderStroke(1.dp, WizHabitTheme.colors.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = WizHabitSpacing.sm, vertical = WizHabitSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(WizHabitSpacing.xs))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = fgColor,
            )
        }
    }
}
