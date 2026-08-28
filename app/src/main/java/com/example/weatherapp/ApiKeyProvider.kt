package com.example.weatherapp

import java.io.File
import java.util.Properties

object ApiKeyProvider {

    fun getApiKey(): String {

        val properties = Properties()

        val localPropertiesFile = File(
            System.getProperty("user.dir"),
            "local.properties"
        )

        if (localPropertiesFile.exists()) {
            localPropertiesFile.inputStream().use {
                properties.load(it)
            }
        }

        return properties.getProperty(
            "OPEN_WEATHER_API_KEY",
            ""
        )
    }
}