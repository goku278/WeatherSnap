package com.example.weatherapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WeatherSnapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}