package com.example.weatherapp.di

import com.example.weatherapp.data.repository.ReportRepository
import com.example.weatherapp.data.repository.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideWeatherRepository(
        geocodingApi: com.example.weatherapp.data.remote.GeocodingApi,
        weatherApi: com.example.weatherapp.data.remote.WeatherApi
    ): WeatherRepository {
        return WeatherRepository(geocodingApi, weatherApi)
    }
    
    @Provides
    @Singleton
    fun provideReportRepository(
        dao: com.example.weatherapp.data.local.WeatherReportDao
    ): ReportRepository {
        return ReportRepository(dao)
    }
}