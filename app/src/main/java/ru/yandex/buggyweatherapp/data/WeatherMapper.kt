package ru.yandex.buggyweatherapp.data

import ru.yandex.buggyweatherapp.presentation.model.WeatherData
import ru.yandex.buggyweatherapp.data.model.WeatherResponseDTO

fun WeatherResponseDTO.toWeatherData(): WeatherData {

    return WeatherData(
        cityName = name,
        country = sys.country,
        temperature = main.temp,
        feelsLike = main.feelsLike,
        minTemp = main.tempMin,
        maxTemp = main.tempMax,
        humidity = main.humidity.toInt(),
        pressure = main.pressure.toInt(),
        windSpeed = wind.speed,
        windDirection = wind.deg?.toInt() ?: 0,
        description = weather[0].description,
        icon = weather[0].icon,
        cloudiness = clouds.all.toInt(),
        sunriseTime = sys.sunrise,
        sunsetTime = sys.sunset,
        timezone = timezone.toInt(),
        timestamp = dt,
        rawApiData = toString(),
        rain = rain?.the1H,
        snow = snow?.the1H,
    )
}
