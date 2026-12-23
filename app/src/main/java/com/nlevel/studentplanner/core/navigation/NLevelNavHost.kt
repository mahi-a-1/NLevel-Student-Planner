
package com.nlevel.studentplanner.core.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.features.auth.presentation.LoginScreen
import com.nlevel.studentplanner.features.auth.presentation.RegisterScreen
import com.nlevel.studentplanner.features.auth.presentation.SetPasswordScreen
import com.nlevel.studentplanner.features.auth.presentation.WelcomeScreen
import com.nlevel.studentplanner.features.calendar.CalendarScreen
import com.nlevel.studentplanner.features.dashboard.DashboardScreen
import com.nlevel.studentplanner.features.onboarding.presentation.OnboardingScreen
import com.nlevel.studentplanner.features.profile.ProfileScreen
import com.nlevel.studentplanner.features.reminders.presentation.ReminderViewModel
import com.nlevel.studentplanner.features.schedule.ScheduleViewModel
import com.nlevel.studentplanner.features.study_planner.presentation.StudyViewModel
import com.nlevel.studentplanner.features.rate_us.RateUsScreen
import com.nlevel.studentplanner.features.reminders.RemindersScreen
import com.nlevel.studentplanner.features.reports.ReportsScreen
import com.nlevel.studentplanner.features.reports.presentation.ReportsViewModel
import com.nlevel.studentplanner.features.settings.SettingsScreen
import com.nlevel.studentplanner.features.settings.presentation.SettingsViewModel
import com.nlevel.studentplanner.features.statistics.StatisticsScreen
import com.nlevel.studentplanner.features.study_planner.StudyPlannerScreen
import com.nlevel.studentplanner.features.tasks.TasksScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nlevel.studentplanner.NLevelApplication
import com.nlevel.studentplanner.features.tasks.presentation.TasksViewModel
import androidx.core.content.edit

import com.nlevel.studentplanner.features.auth.presentation.ForgotPasswordScreen

object AuthRoutes {
    const val ONBOARDING = "onboarding"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SET_PASSWORD = "set_password"
    const val FORGOT_PASSWORD = "forgot_password"
    const val SETTINGS = "settings"
    const val REPORTS = "reports"
    const val RATE_US = "rate_us"
}

@Composable
fun NLevelNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        composable(AuthRoutes.ONBOARDING) {
            OnboardingScreen(
                onFinished = {
                    context.getSharedPreferences(
                        "nlevel_preferences",
                        Context.MODE_PRIVATE
                    ).edit {
                        putBoolean("onboarding_completed", true)
                    }

                    navController.navigate(AuthRoutes.WELCOME) {
                        popUpTo(AuthRoutes.ONBOARDING) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(AuthRoutes.WELCOME) {
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(AuthRoutes.LOGIN)
                }
            )
        }

        composable(AuthRoutes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigateToDashboard()
                },
                onNavigateToRegister = {
                    navController.navigate(AuthRoutes.REGISTER)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(AuthRoutes.FORGOT_PASSWORD)
                },
                onGoogleSignInSuccess = {
                    navController.navigate(AuthRoutes.SET_PASSWORD)
                }
            )
        }

        composable(AuthRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(AuthRoutes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigateToDashboard()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(AuthRoutes.SET_PASSWORD) {
            SetPasswordScreen(
                onComplete = {
                    navController.navigateToDashboard()
                },
                onSkip = {
                    navController.navigateToDashboard()
                }
            )
        }

        composable(AuthRoutes.SETTINGS) {
            val appContainer = (context.applicationContext as NLevelApplication).container
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = appContainer.settingsViewModelFactory
            )

            SettingsScreen(
                viewModel = settingsViewModel,
                onLogout = {
                    // Sign out from Firebase
                    FirebaseAuth.getInstance().signOut()

                    // Clear previous screens and open Welcome
                    navController.navigate(AuthRoutes.WELCOME) {
                        popUpTo(0) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AuthRoutes.REPORTS) {
            val appContainer = (context.applicationContext as NLevelApplication).container
            val reportsViewModel: ReportsViewModel = viewModel(
                factory = appContainer.reportsViewModelFactory
            )

            ReportsScreen(
                viewModel = reportsViewModel
            )
        }

        composable(AuthRoutes.RATE_US) {
            RateUsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(NLevelDestination.DASHBOARD.route) {
            val appContainer = (context.applicationContext as NLevelApplication).container
            LaunchedEffect(appContainer.taskRepository) {
                appContainer.taskRepository.requestPendingSync()
            }
            val tasksFlow = remember(appContainer.taskRepository) {
                appContainer.taskRepository.observeTasks()
            }
            val tasks by tasksFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            val scheduleViewModel: ScheduleViewModel = viewModel(
                factory = appContainer.scheduleViewModelFactory
            )
            val courses by scheduleViewModel.courses.collectAsStateWithLifecycle()

            DashboardScreen(
                tasks = tasks,
                courses = courses,
                onOpenStatistics = {
                    navController.navigate(NLevelDestination.STATISTICS.route)
                },
                onOpenReminders = {
                    navController.navigate(NLevelDestination.REMINDERS.route)
                }
            )
        }

        composable(NLevelDestination.TASKS.route) {
            val appContainer = (context.applicationContext as NLevelApplication).container

            val tasksViewModel: TasksViewModel = viewModel(
                factory = appContainer.tasksViewModelFactory
            )

            TasksScreen(
                viewModel = tasksViewModel
            )
        }

        composable(NLevelDestination.CALENDAR.route) {
            val appContainer = (context.applicationContext as NLevelApplication).container
            val scheduleViewModel: ScheduleViewModel = viewModel(
                factory = appContainer.scheduleViewModelFactory
            )
            val tasksViewModel: TasksViewModel = viewModel(
                factory = appContainer.tasksViewModelFactory
            )
            CalendarScreen(
                scheduleViewModel = scheduleViewModel,
                tasksViewModel = tasksViewModel
            )
        }

        composable(NLevelDestination.STUDY.route) {
            val appContainer = (context.applicationContext as NLevelApplication).container
            val studyViewModel: StudyViewModel = viewModel(
                factory = appContainer.studyViewModelFactory
            )
            StudyPlannerScreen(viewModel = studyViewModel)
        }

        composable(NLevelDestination.PROFILE.route) {
            ProfileScreen(
                onNavigateToSettings = {
                    navController.navigate(AuthRoutes.SETTINGS)
                },
                onNavigateToReports = {
                    navController.navigate(AuthRoutes.REPORTS)
                },
                onNavigateToRateUs = {
                    navController.navigate(AuthRoutes.RATE_US)
                },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(AuthRoutes.WELCOME) {
                        popUpTo(0) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(NLevelDestination.STATISTICS.route) {
            val appContainer = (context.applicationContext as NLevelApplication).container
            LaunchedEffect(appContainer.taskRepository) {
                appContainer.taskRepository.requestPendingSync()
            }
            val tasksFlow = remember(appContainer.taskRepository) {
                appContainer.taskRepository.observeTasks()
            }
            val tasks by tasksFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            val scheduleViewModel: ScheduleViewModel = viewModel(
                factory = appContainer.scheduleViewModelFactory
            )
            val courses by scheduleViewModel.courses.collectAsStateWithLifecycle()
            val events by scheduleViewModel.events.collectAsStateWithLifecycle()
            val studyViewModel: StudyViewModel = viewModel(
                factory = appContainer.studyViewModelFactory
            )
            val sessions by studyViewModel.sessions.collectAsStateWithLifecycle()
            StatisticsScreen(
                tasks = tasks,
                courses = courses,
                events = events,
                sessions = sessions
            )
        }

        composable(NLevelDestination.REMINDERS.route) {
            val appContainer = (context.applicationContext as NLevelApplication).container
            val reminderViewModel: ReminderViewModel = viewModel(
                factory = appContainer.reminderViewModelFactory
            )
            val tasksViewModel: TasksViewModel = viewModel(
                factory = appContainer.tasksViewModelFactory
            )
            val scheduleViewModel: ScheduleViewModel = viewModel(
                factory = appContainer.scheduleViewModelFactory
            )
            val studyViewModel: StudyViewModel = viewModel(
                factory = appContainer.studyViewModelFactory
            )
            RemindersScreen(
                reminderViewModel = reminderViewModel,
                tasksViewModel = tasksViewModel,
                scheduleViewModel = scheduleViewModel,
                studyViewModel = studyViewModel
            )
        }
    }
}

private fun NavHostController.navigateToDashboard() {
    navigate(NLevelDestination.DASHBOARD.route) {
        popUpTo(AuthRoutes.WELCOME) {
            inclusive = true
        }
        launchSingleTop = true
    }
}
