package com.nlevel.studentplanner.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nlevel.studentplanner.features.auth.AuthScreen
import com.nlevel.studentplanner.features.calendar.CalendarScreen
import com.nlevel.studentplanner.features.dashboard.DashboardScreen
import com.nlevel.studentplanner.features.reminders.RemindersScreen
import com.nlevel.studentplanner.features.statistics.StatisticsScreen
import com.nlevel.studentplanner.features.study_planner.StudyPlannerScreen
import com.nlevel.studentplanner.features.tasks.TasksScreen
import com.nlevel.studentplanner.features.timetable.TimetableScreen

/**
 * Navigation graph connecting NLevel's primary tabs and authentication.
 */
@Composable
fun NLevelNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startRoute: String = NLevelDestination.AUTH.route
) {
    NavHost(
        navController = navController,
        startDestination = startRoute,
        modifier = modifier
    ) {
        composable(NLevelDestination.AUTH.route) {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(NLevelDestination.DASHBOARD.route) {
                        popUpTo(NLevelDestination.AUTH.route) { inclusive = true }
                    }
                }
            )
        }
        composable(NLevelDestination.DASHBOARD.route) {
            DashboardScreen(
                onOpenStatistics = {
                    navController.navigate(NLevelDestination.STATISTICS.route) {
                        launchSingleTop = true
                    }
                },
                onOpenReminders = {
                    navController.navigate(NLevelDestination.REMINDERS.route) {
                        launchSingleTop = true
                    }
                },
                onLogout = {
                    navController.navigate(NLevelDestination.AUTH.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(NLevelDestination.TIMETABLE.route) {
            TimetableScreen()
        }
        composable(NLevelDestination.TASKS.route) {
            TasksScreen()
        }
        composable(NLevelDestination.CALENDAR.route) {
            CalendarScreen()
        }
        composable(NLevelDestination.STUDY.route) {
            StudyPlannerScreen()
        }
        composable(NLevelDestination.STATISTICS.route) {
            StatisticsScreen()
        }
        composable(NLevelDestination.REMINDERS.route) {
            RemindersScreen()
        }
    }
}
