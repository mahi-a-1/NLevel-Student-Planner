package com.nlevel.studentplanner.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nlevel.studentplanner.R
import com.nlevel.studentplanner.core.network.SupabaseManager
import com.nlevel.studentplanner.core.navigation.NLevelDestination
import com.nlevel.studentplanner.core.navigation.NLevelNavHost
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Root app shell hosting the top app bar, bottom navigation bar, and feature navigation graph.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NLevelApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentNavDestination = navBackStackEntry?.destination
    val currentDestination = NLevelDestination.fromRoute(currentNavDestination?.route)
        ?: NLevelDestination.DASHBOARD

    val sessionStatus by SupabaseManager.client.auth.sessionStatus.collectAsStateWithLifecycle(initialValue = SessionStatus.Initializing)

    LaunchedEffect(sessionStatus, currentDestination) {
        if (sessionStatus is SessionStatus.Authenticated && currentDestination == NLevelDestination.AUTH) {
            navController.navigate(NLevelDestination.DASHBOARD.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val showBars = currentDestination != NLevelDestination.AUTH
    var showProfileMenu by remember { mutableStateOf(false) }
    val currentUser = remember(sessionStatus) {
        try { SupabaseManager.client.auth.currentUserOrNull() } catch (_: Exception) { null }
    }
    val userEmail = currentUser?.email ?: "Student Account"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (showBars) {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(currentDestination.titleRes),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        if (!currentDestination.showInBottomBar) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_navigate_back)
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentDestination.showInBottomBar) {
                            IconButton(
                                onClick = {
                                    navigateToSecondary(navController, NLevelDestination.STATISTICS)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BarChart,
                                    contentDescription = stringResource(R.string.cd_open_statistics)
                                )
                            }
                            IconButton(
                                onClick = {
                                    navigateToSecondary(navController, NLevelDestination.REMINDERS)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.cd_open_reminders)
                                )
                            }

                            // Profile Avatar Icon after notifications
                            Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                                Surface(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable { showProfileMenu = true },
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = "Profile",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showProfileMenu,
                                    onDismissRequest = { showProfileMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(userEmail, style = MaterialTheme.typography.bodySmall) },
                                        onClick = { }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text("Sign Out", color = MaterialTheme.colorScheme.error) },
                                        onClick = {
                                            showProfileMenu = false
                                            CoroutineScope(Dispatchers.IO).launch {
                                                try {
                                                    SupabaseManager.client.auth.signOut()
                                                } catch (_: Exception) {}
                                            }
                                            navController.navigate(NLevelDestination.AUTH.route) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    )
                                }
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
            if (showBars && currentDestination.showInBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    NLevelDestination.bottomBarDestinations.forEach { destination ->
                        val selected = currentNavDestination
                            ?.hierarchy
                            ?.any { it.route == destination.route } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(navController, destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) {
                                        destination.selectedIcon
                                    } else {
                                        destination.unselectedIcon
                                    },
                                    contentDescription = stringResource(destination.labelRes)
                                )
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
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NLevelNavHost(
            navController = navController,
            modifier = if (showBars) Modifier.padding(innerPadding) else Modifier.fillMaxSize()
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
    destination: NLevelDestination
) {
    navController.navigate(destination.route) {
        launchSingleTop = true
    }
}
