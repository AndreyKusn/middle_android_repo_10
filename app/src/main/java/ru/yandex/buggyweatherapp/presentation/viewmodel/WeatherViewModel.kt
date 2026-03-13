package ru.yandex.buggyweatherapp.presentation.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.data.repository.LocationRepository
import ru.yandex.buggyweatherapp.data.repository.WeatherRepository
import ru.yandex.buggyweatherapp.presentation.model.Location
import ru.yandex.buggyweatherapp.presentation.model.WeatherData
import ru.yandex.buggyweatherapp.presentation.workmanager.WeatherRefreshWorker
import ru.yandex.buggyweatherapp.utils.ImageLoader
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository,
    private val workManager: WorkManager,
) : ViewModel() {

    val weatherData = MutableLiveData<WeatherData>()
    val currentLocation = MutableLiveData<Location>()
    val isLoading = MutableLiveData<Boolean>()
    val error = MutableLiveData<String?>()
    val cityName = MutableLiveData<String>()


    init {
        fetchCurrentLocationWeather()
        startAutoRefresh()
    }


    fun fetchCurrentLocationWeather() {
        isLoading.value = true
        error.value = null

        viewModelScope.launch(Dispatchers.IO) {

            locationRepository.getCurrentLocation { location ->
                if (location != null) {
                    currentLocation.postValue(location)


                    val cityNameFromLocation = locationRepository.getCityNameFromLocation(location)
                    cityName.postValue(cityNameFromLocation ?: "Unknown City")

                    getWeatherForLocation(location)
                } else {
                    isLoading.postValue(false)
                    error.postValue("Unable to get current location")
                }
            }
        }
    }

    fun getWeatherForLocation(location: Location) {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading.postValue(true)
            error.postValue(null)

            val result = weatherRepository.getWeatherByLocation(location)

            if (result.weatherData != null) {
                weatherData.postValue(result.weatherData)
            } else {
                error.postValue(result.errorMessage ?: "Unknown error")
            }

            isLoading.postValue(false)
        }
    }

    fun searchWeatherByCity(city: String) {
        if (city.isBlank()) {
            error.value = "City name cannot be empty"
            return
        }

        isLoading.value = true
        error.value = null

        viewModelScope.launch(Dispatchers.IO) {
            val result = weatherRepository.getWeatherByCity(city)

            if (result.weatherData != null) {
                weatherData.postValue(result.weatherData)
                cityName.postValue(result.weatherData.cityName)
                currentLocation.postValue(Location(0.0, 0.0, result.weatherData.cityName))
            } else {
                error.postValue(result.errorMessage ?: "Unknown error")
            }
            isLoading.postValue(false)
        }
    }


    fun formatTemperature(temp: Double): String {
        return "${temp.toInt()}°C"
    }


    fun loadWeatherIcon(iconCode: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val iconUrl = "https://openweathermap.org/img/wn/$iconCode@2x.png"
            ImageLoader.loadImage(iconUrl)
        }
    }


    private fun startAutoRefresh() {
        val workRequest = PeriodicWorkRequestBuilder<WeatherRefreshWorker>(
            repeatInterval = 1,
            repeatIntervalTimeUnit = TimeUnit.MINUTES,
        )
            .build()

        workManager.enqueueUniquePeriodicWork(
            "WeatherRefresh",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest,
        )
    }


    fun toggleFavorite() {
        weatherData.value?.let {
            it.isFavorite = !it.isFavorite

            weatherData.value = it
        }
    }


    override fun onCleared() {
        super.onCleared()
        workManager
            .cancelUniqueWork("WeatherRefresh")
    }
}