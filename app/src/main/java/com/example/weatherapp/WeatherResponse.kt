package com.example.weatherapp

data class WeatherResponse(
    val name: String,
    val sys: Sys,
    val main: Main,
    val wind: Wind,
    val weather: List<Weather>
)

data class Sys(
    val country: String,
    val sunrise: Long,
    val sunset: Long
)

data class Main(
    val temp: Double,
    val temp_min: Double,
    val temp_max: Double,
    val pressure: Int,
    val humidity: Int
)

data class Wind(
    val speed: Double
)

data class Weather(
    val description: String
)
