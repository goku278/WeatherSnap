package com.example.weatherapp.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val format = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    
    fun format(date: Date): String {
        return format.format(date)
    }
}