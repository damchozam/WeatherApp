package com.example.weatherapp

data class WeatherRecord(
    val id: Int,
    val location: String,
    val temperature: String,
    val condition: String,
    val humidity: String,
    val windSpeed: String,
    val date: String
)