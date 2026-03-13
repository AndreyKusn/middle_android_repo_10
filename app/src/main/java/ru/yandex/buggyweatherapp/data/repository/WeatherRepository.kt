package ru.yandex.buggyweatherapp.data.repository

import ru.yandex.buggyweatherapp.data.model.WeatherResponse
import ru.yandex.buggyweatherapp.presentation.model.Location

interface WeatherRepository {

    suspend fun getWeatherByLocation(location: Location): WeatherResponse
    suspend fun getWeatherByCity(cityName: String): WeatherResponse

}