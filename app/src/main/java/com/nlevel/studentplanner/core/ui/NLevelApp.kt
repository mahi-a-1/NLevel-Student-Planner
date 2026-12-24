package com.nlevel.studentplanner.core.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.nlevel.studentplanner.R
import com.nlevel.studentplanner.core.navigation.AuthRoutes
import com.nlevel.studentplanner.core.navigation.NLevelDestination
import com.nlevel.studentplanner.core.navigation.NLevelNavHost
import com.nlevel.studentplanner.ui.theme.NLevelTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NLevelApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current

    val onboardingCompleted = context.getSharedPreferences(
        "nlevel_preferences",
        Context.MODE_PRIVATE
    ).getBoolean("onboarding_completed", false)

    val startDestination = when {
        FirebaseAuth.getInstance().currentUser != null ->
            NLevelDestination.DASHBOARD.route

        onboardingCompleted ->
            AuthRoutes.WELCOME

        else ->
            AuthRoutes.ONBOARDING
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentNavDestination = navBackStackEntry?.destination

    val isSecondaryScreen = currentNavDestination?.route in listOf(
        AuthRoutes.SETTINGS,
        AuthRoutes.REPORTS,
        AuthRoutes.RATE_US,
        NLevelDestination.PROFILE.route
    )

    val currentDestination =
        NLevelDestination.fromRoute(currentNavDestination?.route)

    val showAppChrome = currentDestination != null || isSecondaryScreen

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            if (showAppChrome) {
                TopAppBar(
                    title = {
                        Text(
                            text = when (currentNavDestination?.route) {
                                AuthRoutes.SETTINGS -> "Settings"
                                AuthRoutes.REPORTS -> stringResource(R.string.title_reports)
                                AuthRoutes.RATE_US -> stringResource(R.string.title_rate_us)
                                NLevelDestination.PROFILE.route -> stringResource(R.string.title_profile)
                                else -> if (currentDestination != null) stringResource(currentDestination.titleRes) else ""
                            },
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },

                    navigationIcon = {
                        if (isSecondaryScreen ||
                            currentDestination?.showInBottomBar == false
                        ) {
                            IconButton(
                                onClick = {
                                    navController.navigateUp()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_navigate_back)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    navigateToSecondary(
                                        navController,
                                        NLevelDestination.PROFILE
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Open profile menu"
                                )
                            }
                        }
                    },

                    actions = {
                        if (currentDestination?.showInBottomBar == true) {
                            IconButton(
                                onClick = {
                                    navigateToSecondary(
                                        navController,
                                        NLevelDestination.REMINDERS
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.cd_open_reminders)
                                )
                            }
                        }
                    },

                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        },

        bottomBar = {
            if (currentDestination?.showInBottomBar == true) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    NavigationBar(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        NLevelDestination.bottomBarDestinations.forEach { destination ->

                            val selected = currentNavDestination
                                ?.hierarchy
                                ?.any { it.route == destination.route } == true

                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navigateToTopLevel(navController, destination)
                                },
                                icon = {
                                    if (destination == NLevelDestination.TASKS) {
                                        Spacer(modifier = Modifier.size(24.dp))
                                    } else {
                                        Icon(
                                            imageVector = if (selected) {
                                                destination.selectedIcon
                                            } else {
                                                destination.unselectedIcon
                                            },
                                            contentDescription = stringResource(
                                                destination.labelRes
                                            )
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = if (
                                        destination == NLevelDestination.TASKS
                                    ) {
                                        Color.Transparent
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    FloatingActionButton(
                        onClick = {
                            navigateToTopLevel(navController, NLevelDestination.TASKS)
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-16).dp)
                            .size(64.dp),
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            imageVector = NLevelDestination.TASKS.selectedIcon,
                            contentDescription = stringResource(NLevelDestination.TASKS.labelRes)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NLevelNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

private fun navigateToTopLevel(
    navController: NavHostController,
    destination: NLevelDestination
) {
    navController.navigate(destination.route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

private fun navigateToSecondary(
    navController: NavHostController,
    route: String
) {
    navController.navigate(route) {
        launchSingleTop = true
    }
}

private fun navigateToSecondary(
    navController: NavHostController,
    destination: NLevelDestination
) {
    navigateToSecondary(navController, destination.route)
}

@Preview(showBackground = true)
@Composable
private fun NLevelAppLightProfilePreview() {
    NLevelTheme() {
        NLevelApp()
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun NLevelAppDarkPreview() {
    NLevelTheme() {
        NLevelApp()
    }
}
