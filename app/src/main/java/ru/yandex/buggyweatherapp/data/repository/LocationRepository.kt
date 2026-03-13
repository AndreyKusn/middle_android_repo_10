package ru.yandex.buggyweatherapp.data.repository

import ru.yandex.buggyweatherapp.presentation.model.Location

interface LocationRepository {

    fun getCurrentLocation(callback: (Location?) -> Unit)
    fun getCurrentLocationSync(): Location?
    fun getCityNameFromLocation(location: Location): String?
    fun startLocationTracking()

}
