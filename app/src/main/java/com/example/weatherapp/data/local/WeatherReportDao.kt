package com.example.weatherapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.weatherapp.data.local.entity.WeatherReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherReportDao {
    
    @Query("SELECT * FROM weather_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<WeatherReportEntity>>
    
    @Insert
    suspend fun insertReport(report: WeatherReportEntity): Long
    
    @Query("DELETE FROM weather_reports WHERE id = :id")
    suspend fun deleteReport(id: Long)
}