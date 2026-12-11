
package com.nlevel.studentplanner.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.ui.graphics.vector.ImageVector
import com.nlevel.studentplanner.R

/**
 * Top-level and secondary navigation destinations across NLevel's 7 modules.
 */
enum class NLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:StringRes val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showInBottomBar: Boolean
) {
    DASHBOARD(
        route = "dashboard",
        labelRes = R.string.nav_dashboard,
        titleRes = R.string.title_dashboard,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        showInBottomBar = true
    ),
    TIMETABLE(
        route = "timetable",
        labelRes = R.string.nav_timetable,
        titleRes = R.string.nav_timetable,
        selectedIcon = Icons.Rounded.Schedule,
        unselectedIcon = Icons.Outlined.Schedule,
        showInBottomBar = true
    ),
    TASKS(
        route = "tasks",
        labelRes = R.string.nav_tasks,
        titleRes = R.string.nav_tasks,
        selectedIcon = Icons.Rounded.TaskAlt,
        unselectedIcon = Icons.Outlined.TaskAlt,
        showInBottomBar = true
    ),
    CALENDAR(
        route = "calendar",
        labelRes = R.string.nav_calendar,
        titleRes = R.string.nav_calendar,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        showInBottomBar = true
    ),
    STUDY(
        route = "study_planner",
        labelRes = R.string.nav_study,
        titleRes = R.string.title_study_planner,
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        showInBottomBar = true
    ),
    PROFILE(
        route = "profile",
        labelRes = R.string.nav_profile,
        titleRes = R.string.title_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        showInBottomBar = true
    ),
    STATISTICS(
        route = "statistics",
        labelRes = R.string.nav_statistics,
        titleRes = R.string.nav_statistics,
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        showInBottomBar = false
    ),
    REMINDERS(
        route = "reminders",
        labelRes = R.string.nav_reminders,
        titleRes = R.string.nav_reminders,
        selectedIcon = Icons.Rounded.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        showInBottomBar = false
    );

    companion object {
        val bottomBarDestinations: List<NLevelDestination> =
            entries.filter { it.showInBottomBar }

        fun fromRoute(route: String?): NLevelDestination? =
            entries.firstOrNull { it.route == route }
    }
}
