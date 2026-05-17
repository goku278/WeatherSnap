package com.example.weatherapp.view

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun WeatherSnapNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Weather.route
    ) {
        composable(Screen.Weather.route) {
            WeatherSnap2(
                onNavigateToCreateReport = { cityName, latitude, longitude ->
                    navController.navigate(Screen.CreateReport.passArgs(cityName, latitude, longitude))
                },
                onNavigateToSavedReports = {
                    navController.navigate(Screen.SavedReports.route)
                }
            )
        }

        composable(
            route = Screen.CreateReport.route,
            arguments = listOf(
                navArgument("cityName") { type = NavType.StringType },
                navArgument("latitude") { type = NavType.StringType },
                navArgument("longitude") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cityName = backStackEntry.arguments?.getString("cityName") ?: ""
            val latitude = backStackEntry.arguments?.getString("latitude")?.toDoubleOrNull() ?: 0.0
            val longitude = backStackEntry.arguments?.getString("longitude")?.toDoubleOrNull() ?: 0.0

            // Important: Listen for result from camera
            val savedStateHandle = navController.previousBackStackEntry?.savedStateHandle

            CreateReport2(
                cityName = cityName,
                latitude = latitude,
                longitude = longitude,
                onNavigateToCamera = {
                    // Navigate to camera and set a key to expect result
                    navController.navigate(Screen.Camera.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onReportSaved = {
                    navController.navigate(Screen.SavedReports.route) {
                        popUpTo(Screen.Weather.route) { inclusive = false }
                    }
                },
                navController = navController
            )
        }

        composable(Screen.Camera.route) {
            CustomCameraScreen2(
                onImageCaptured = { imagePath ->

                    // Send result back to previous screen
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("captured_image", imagePath)

                    navController.popBackStack()
                },

                onClose = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.SavedReports.route) {
            SaveReportScreen2(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}