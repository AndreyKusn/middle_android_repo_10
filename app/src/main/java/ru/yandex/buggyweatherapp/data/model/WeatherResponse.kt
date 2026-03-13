package ru.yandex.buggyweatherapp.data.model

import ru.yandex.buggyweatherapp.presentation.model.WeatherData

data class WeatherResponse (
    val weatherData: WeatherData?,
    val errorMessage: String? = null,
)