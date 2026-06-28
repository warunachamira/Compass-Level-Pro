package com.example.ui.navigation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.home.HomeScreen
import com.example.ui.compass.CompassScreen
import com.example.ui.bubble.BubbleScreen
import com.example.ui.surface.SurfaceScreen
import com.example.ui.inclinometer.InclinometerScreen
import com.example.ui.sensorinfo.SensorInfoScreen
import com.example.ui.calibration.CalibrationScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val COMPASS = "compass"
    const val BUBBLE = "bubble"
    const val SURFACE = "surface"
    const val INCLINOMETER = "inclinometer"
    const val SENSOR_INFO = "sensor_info"
    const val CALIBRATION = "calibration"
    const val SETTINGS = "settings"
}

data class BottomNavItem(val title: String, val route: String, val icon: ImageVector)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem("Dashboard", Routes.HOME, Icons.Default.Dashboard),
        BottomNavItem("Compass", Routes.COMPASS, Icons.Default.Explore),
        BottomNavItem("Bubble", Routes.BUBBLE, Icons.Default.AlignHorizontalCenter),
        BottomNavItem("Surface", Routes.SURFACE, Icons.Default.GridView),
        BottomNavItem("Slope", Routes.INCLINOMETER, Icons.Default.Architecture),
        BottomNavItem("Sensors", Routes.SENSOR_INFO, Icons.Default.Info),
        BottomNavItem("Calibrate", Routes.CALIBRATION, Icons.Default.Build),
        BottomNavItem("Settings", Routes.SETTINGS, Icons.Default.Settings)
    )

    Scaffold(
        bottomBar = {
            if (currentRoute != Routes.SPLASH) {
                BottomAppBar {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentRoute == item.route
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (!isSelected) {
                                        navController.navigate(item.route) {
                                            popUpTo(Routes.COMPASS) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                label = { Text(item.title) },
                                leadingIcon = {
                                    Icon(item.icon, contentDescription = item.title)
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.SPLASH) { SplashScreen(navController) }
            composable(Routes.HOME) { HomeScreen(navController) }
            composable(Routes.COMPASS) { CompassScreen(navController) }
            composable(Routes.BUBBLE) { BubbleScreen(navController) }
            composable(Routes.SURFACE) { SurfaceScreen(navController) }
            composable(Routes.INCLINOMETER) { InclinometerScreen(navController) }
            composable(Routes.SENSOR_INFO) { SensorInfoScreen(navController) }
            composable(Routes.CALIBRATION) { CalibrationScreen(navController) }
            composable(Routes.SETTINGS) { SettingsScreen(navController) }
        }
    }
}
