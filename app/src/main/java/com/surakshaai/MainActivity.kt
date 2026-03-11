package com.surakshaai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.surakshaai.data.DatabaseModule
import com.surakshaai.services.LocationService
import com.surakshaai.services.CrimeDataSeeder
import com.surakshaai.ui.screens.FakeCallScreen
import com.surakshaai.ui.screens.GuardianScreen
import com.surakshaai.ui.screens.HomeScreen
import com.surakshaai.ui.screens.MapScreen
import com.surakshaai.ui.screens.SettingsScreen
import com.surakshaai.ui.theme.SurakshaAITheme
import com.surakshaai.viewmodel.GuardianViewModel
import com.surakshaai.viewmodel.HomeViewModelFactory
import com.surakshaai.viewmodel.MapViewModel
import com.surakshaai.viewmodel.SettingsViewModelFactory
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SurakshaAITheme {
                SurakshaAIApp()
            }
        }
    }
}

@Composable
fun SurakshaAIApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val context = LocalContext.current
    val database = DatabaseModule.provideDatabase(context)
    val locationService = LocationService(context)
    val seeder = remember { CrimeDataSeeder(context, database.crimeReportDao()) }

    LaunchedEffect(Unit) {
        seeder.seedIfEmpty()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 8.dp
            ) {
                val navItems = listOf(
                    NavItem("home", "Home", Icons.Default.Home),
                    NavItem("map", "Safe Map", Icons.Default.Map),
                    NavItem("guardians", "Guardians", Icons.Default.Person),
                    NavItem("settings", "Settings", Icons.Default.Settings)
                )

                navItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        icon = {
                            Icon(
                                item.icon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .padding(padding)
                .systemBarsPadding()
        ) {
            composable("home") {
                val factory = HomeViewModelFactory(context)
                val homeViewModel: com.surakshaai.viewmodel.HomeViewModel = viewModel(factory = factory)
                val mapViewModel = viewModel { MapViewModel(locationService, database.crimeReportDao(), database.sosEventDao()) }
                val guardianViewModel = viewModel { GuardianViewModel(database.guardianDao()) }
                HomeScreen(
                    viewModel = homeViewModel,
                    onFakeCall = { navController.navigate("fake_call") },
                    onNavigateToMap = { navController.navigate("map") },
                    onNavigateToGuardians = { navController.navigate("guardians") },
                    onNavigateToSettings = { navController.navigate("settings") },
                    mapViewModel = mapViewModel,
                    guardianViewModel = guardianViewModel
                )
            }
            composable("map") {
                MapScreen(
                    viewModel = viewModel { MapViewModel(locationService, database.crimeReportDao(), database.sosEventDao()) }
                )
            }
            composable("guardians") {
                GuardianScreen(
                    viewModel = viewModel { GuardianViewModel(database.guardianDao()) }
                )
            }
            composable("settings") {
                val settingsFactory = SettingsViewModelFactory(context)
                val settingsViewModel: com.surakshaai.viewmodel.SettingsViewModel = viewModel(factory = settingsFactory)
                SettingsScreen(viewModel = settingsViewModel)
            }
            composable("fake_call") {
                FakeCallScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

data class NavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)