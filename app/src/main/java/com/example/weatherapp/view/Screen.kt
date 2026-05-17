package com.example.weatherapp.view

sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object CreateReport : Screen("create_report/{cityName}/{latitude}/{longitude}") {
        fun passArgs(cityName: String, latitude: Double, longitude: Double): String {
            // Convert to String to avoid type issues in navigation
            return "create_report/$cityName/${latitude.toString()}/${longitude.toString()}"
        }
    }
    object Camera : Screen("camera")
    object SavedReports : Screen("saved_reports")
}