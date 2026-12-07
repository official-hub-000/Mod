package com.modstudio.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.modstudio.app.StudioViewModel
import com.modstudio.app.ui.screens.AppDetailScreen
import com.modstudio.app.ui.screens.AppsScreen
import com.modstudio.app.ui.screens.HomeScreen
import com.modstudio.app.ui.screens.JobsScreen
import com.modstudio.app.ui.screens.SettingsScreen

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val bottomDestinations = listOf(
    BottomDestination("home", "Home", Icons.Outlined.Home),
    BottomDestination("apps", "Apps", Icons.Outlined.List),
    BottomDestination("jobs", "Builds", Icons.Outlined.Star),
    BottomDestination("settings", "Settings", Icons.Outlined.Settings),
)

@Composable
fun StudioApp(viewModel: StudioViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val jobs by viewModel.jobs.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomDestinations.forEach { destination ->
                    val selected = currentRoute == destination.route ||
                        (destination.route == "apps" && currentRoute?.startsWith("app/") == true)
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = androidx.compose.ui.Modifier.padding(innerPadding),
        ) {
            composable("home") {
                HomeScreen(
                    jobs = jobs,
                    onOpenApps = { navController.navigate("apps") },
                    onOpenJobs = { navController.navigate("jobs") },
                )
            }
            composable("apps") {
                AppsScreen(
                    onOpenTarget = { targetId -> navController.navigate("app/$targetId") },
                )
            }
            composable("app/{appId}") { entry ->
                AppDetailScreen(
                    appId = entry.arguments?.getString("appId").orEmpty(),
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onBuildStarted = { navController.navigate("jobs") },
                )
            }
            composable("jobs") {
                JobsScreen(
                    jobs = jobs,
                    onCancel = viewModel::cancelJob,
                    onDelete = viewModel::deleteJob,
                    onClearFinished = viewModel::clearFinished,
                )
            }
            composable("settings") {
                SettingsScreen(onClearFinished = viewModel::clearFinished)
            }
        }
    }
}
