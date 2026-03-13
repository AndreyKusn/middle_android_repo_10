package ru.yandex.buggyweatherapp.data.repository

import android.util.Log
import retrofit2.Response
import ru.yandex.buggyweatherapp.data.api.WeatherApi
import ru.yandex.buggyweatherapp.data.model.WeatherResponse
import ru.yandex.buggyweatherapp.data.model.WeatherResponseDTO
import ru.yandex.buggyweatherapp.data.toWeatherData
import ru.yandex.buggyweatherapp.presentation.model.Location
import ru.yandex.buggyweatherapp.presentation.model.WeatherData
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val weatherApi: WeatherApi,
) : WeatherRepository {


    private var cachedWeatherData: WeatherData? = null

    override suspend fun getWeatherByLocation(location: Location): WeatherResponse =
        processCall {
            weatherApi.getCurrentWeather(location.latitude, location.longitude)
        }

    override suspend fun getWeatherByCity(cityName: String) =
        processCall {
            weatherApi.getWeatherByCity(cityName)
        }

    private suspend fun processCall(call: suspend () -> Response<WeatherResponseDTO?>): WeatherResponse {
        try {
            val response = call()
            if (response.isSuccessful) {
                val weatherData = response.body()?.toWeatherData()
                cachedWeatherData = weatherData
                return WeatherResponse(weatherData)
            } else {
                return WeatherResponse(null, "API Error: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e("WeatherRepository", "Error fetching weather", e)
            return WeatherResponse(null, "Error fetching weather")
        }
    }

    private fun extractLocationFromResponse(json: JsonObject): Location {
        val coord = json.getAsJsonObject("coord")
        val lat = coord.get("lat").asDouble
        val lon = coord.get("lon").asDouble
        val name = json.get("name").asString

        return Location(lat, lon, name)
    }
}