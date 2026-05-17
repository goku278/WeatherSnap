package com.example.weatherapp.data.repository

import com.example.weatherapp.data.local.WeatherReportDao
import com.example.weatherapp.data.local.entity.WeatherReportEntity
import com.example.weatherapp.model.WeatherReport
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepository @Inject constructor(
    private val dao: WeatherReportDao
) {
    
    fun getAllReports(): Flow<List<WeatherReport>> {
        return dao.getAllReports().map { entities ->
            entities.map { entity ->
                WeatherReport(
                    id = entity.id,
                    cityName = entity.cityName,
                    temperature = entity.temperature,
                    condition = entity.condition,
                    humidity = entity.humidity,
                    windSpeed = entity.windSpeed,
                    pressure = entity.pressure,
                    notes = entity.notes,
                    originalImagePath = entity.originalImagePath,
                    compressedImagePath = entity.compressedImagePath,
                    originalSize = entity.originalSize,
                    compressedSize = entity.compressedSize,
                    timestamp = entity.timestamp
                )
            }
        }
    }
    
    suspend fun saveReport(report: WeatherReport): Long {
        val entity = WeatherReportEntity(
            id = report.id,
            cityName = report.cityName,
            temperature = report.temperature,
            condition = report.condition,
            humidity = report.humidity,
            windSpeed = report.windSpeed,
            pressure = report.pressure,
            notes = report.notes,
            originalImagePath = report.originalImagePath,
            compressedImagePath = report.compressedImagePath,
            originalSize = report.originalSize,
            compressedSize = report.compressedSize,
            timestamp = report.timestamp
        )
        return dao.insertReport(entity)
    }
}