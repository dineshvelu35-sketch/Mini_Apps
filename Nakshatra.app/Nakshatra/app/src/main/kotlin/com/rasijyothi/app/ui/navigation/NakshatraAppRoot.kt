package com.rasijyothi.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rasijyothi.app.ui.home.HomeScreen
import com.rasijyothi.app.ui.horoscope.HoroscopeScreen
import com.rasijyothi.app.ui.jathagam.JathagamScreen
import com.rasijyothi.app.ui.more.MoreScreen
import com.rasijyothi.app.ui.panchangam.PanchangamScreen

/** Scaffold with the five-tab bottom navigation bar and the navigation graph. */
@Composable
fun NakshatraAppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                TopLevelRoute.entries.forEach { destination ->
                    val selected = currentDestination?.hierarchy
                        ?.any { it.route == destination.route } == true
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
                        // The visible label already names the tab for screen readers.
                        icon = { Icon(painterResource(destination.iconRes()), contentDescription = null) },
                        label = { Text(stringResource(destination.labelRes())) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelRoute.START.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelRoute.HOME.route) { HomeScreen() }
            composable(TopLevelRoute.HOROSCOPE.route) { HoroscopeScreen() }
            composable(TopLevelRoute.PANCHANGAM.route) { PanchangamScreen() }
            composable(TopLevelRoute.JATHAGAM.route) { JathagamScreen() }
            composable(TopLevelRoute.MORE.route) { MoreScreen() }
        }
    }
}
