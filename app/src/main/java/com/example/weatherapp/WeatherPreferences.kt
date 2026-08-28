package com.example.weatherapp

import android.content.Context

class WeatherPreferences(context: Context) {

    private val preferences =
        context.getSharedPreferences(
            "WeatherPreferences",
            Context.MODE_PRIVATE
        )

    fun saveTemperatureUnit(unit: String) {
        preferences.edit()
            .putString("temperature_unit", unit)
            .apply()
    }

    fun getTemperatureUnit(): String {
        return preferences.getString(
            "temperature_unit",
            "Celsius"
        ) ?: "Celsius"
    }
}