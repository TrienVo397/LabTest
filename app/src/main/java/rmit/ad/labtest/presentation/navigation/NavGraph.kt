package rmit.ad.labtest.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import rmit.ad.labtest.presentation.dashboard.DashboardScreen
import rmit.ad.labtest.presentation.entry.EntryScreen
import rmit.ad.labtest.presentation.history.HistoryScreen

// Bottom navigation items
sealed class BottomNavItem(
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
) {
    object Dashboard : BottomNavItem(Screen.Dashboard.route, Icons.Default.Dashboard, "Dashboard")
    object Entry : BottomNavItem(Screen.Entry.route, Icons.Default.Add, "Add Metric")
    object History : BottomNavItem(Screen.History.route, Icons.Default.History, "History")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthTrackNavigation(
    navController: NavHostController = rememberNavController()
) {
    val items = listOf(
        BottomNavItem.Dashboard,
        BottomNavItem.Entry,
        BottomNavItem.History
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination when
                                // reselecting the same item
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToEntry = {
                        navController.navigate(Screen.Entry.route)
                    },
                    onNavigateToHistory = {
                        navController.navigate(Screen.History.route)
                    }
                )
            }
            
            composable(Screen.Entry.route) {
                EntryScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onMetricSaved = {
                        navController.popBackStack()
                    }
                )
            }
            
            composable(Screen.History.route) {
                HistoryScreen(
                    onEditMetric = { metricId ->
                        navController.navigate(Screen.EditEntry.createRoute(metricId))
                    }
                )
            }
            
            composable(Screen.EditEntry.route) { backStackEntry ->
                val metricId = backStackEntry.arguments?.getString(NavArgs.METRIC_ID)?.toLongOrNull()
                EntryScreen(
                    metricId = metricId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onMetricSaved = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}