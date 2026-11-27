package `in`.wizhy.wizhabit.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Today
import androidx.compose.ui.graphics.vector.ImageVector
import `in`.wizhy.wizhabit.core.designsystem.components.NavBarItem

enum class TopLevelDestination(
    val routeId: String,
    val label: String,
    val icon: ImageVector,
) {
    TODAY("today", "Today", Icons.Rounded.Today),
    CALENDAR("calendar", "Calendar", Icons.Rounded.CalendarMonth),
    STATS("stats", "Stats", Icons.Rounded.BarChart),
    PROFILE("profile", "Profile", Icons.Rounded.Person),
    ;

    fun toNavBarItem() = NavBarItem(
        routeId = routeId,
        label = label,
        icon = icon,
    )

    companion object {
        fun fromRouteId(id: String): TopLevelDestination =
            entries.firstOrNull { it.routeId == id } ?: TODAY
    }
}
