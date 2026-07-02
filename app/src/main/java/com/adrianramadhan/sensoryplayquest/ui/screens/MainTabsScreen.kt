package com.adrianramadhan.sensoryplayquest.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.adrianramadhan.sensoryplayquest.data.ProfileStore

@Composable
fun MainTabsScreen(profileStore: ProfileStore, onPlayGame: (String) -> Unit) {
    val tabNav = rememberNavController()
    val currentEntry by tabNav.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    val tabs = listOf(
        Triple("tab_home",     "Beranda",   Icons.Filled.Home),
        Triple("tab_games",    "Game",      Icons.Filled.SportsEsports),
        Triple("tab_progress", "Progres",   Icons.Filled.BarChart),
        Triple("tab_settings", "Pengaturan",Icons.Filled.Settings),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        selected = currentRoute == route,
                        onClick = {
                            if (currentRoute != route) {
                                tabNav.navigate(route) {
                                    popUpTo(tabNav.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = tabNav,
            startDestination = "tab_home",
            modifier = Modifier.padding(padding)
        ) {
            composable("tab_home")     { HomeScreen(profileStore, onPlayGame) }
            composable("tab_games")    { GamesScreen(profileStore, onPlayGame) }
            composable("tab_progress") { ProgressScreen(profileStore) }
            composable("tab_settings") { SettingsScreen(profileStore) }
        }
    }
}
