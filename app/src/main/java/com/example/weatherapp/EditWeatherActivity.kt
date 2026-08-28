package com.example.weatherapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EditWeatherActivity : AppCompatActivity() {

    private lateinit var etLocation: EditText
    private lateinit var etTemperature: EditText
    private lateinit var etCondition: EditText
    private lateinit var etHumidity: EditText
    private lateinit var etWindSpeed: EditText

    private lateinit var btnUpdate: Button
    private lateinit var btnCancel: Button

    private lateinit var databaseHelper: WeatherDatabaseHelper

    private var weatherId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_edit_weather)

        // Connect XML views
        etLocation = findViewById(R.id.etEditLocation)
        etTemperature = findViewById(R.id.etEditTemperature)
        etCondition = findViewById(R.id.etEditCondition)
        etHumidity = findViewById(R.id.etEditHumidity)
        etWindSpeed = findViewById(R.id.etEditWindSpeed)

        btnUpdate = findViewById(R.id.btnUpdateWeather)
        btnCancel = findViewById(R.id.btnCancelEdit)

        // Database
        databaseHelper = WeatherDatabaseHelper(this)

        // Get the record information sent from SavedWeatherActivity
        weatherId = intent.getIntExtra("WEATHER_ID", -1)

        val location = intent.getStringExtra("LOCATION") ?: ""
        val temperature = intent.getStringExtra("TEMPERATURE") ?: ""
        val condition = intent.getStringExtra("CONDITION") ?: ""
        val humidity = intent.getStringExtra("HUMIDITY") ?: ""
        val windSpeed = intent.getStringExtra("WIND_SPEED") ?: ""

        // Put existing information into the fields
        etLocation.setText(location)
        etTemperature.setText(temperature)
        etCondition.setText(condition)
        etHumidity.setText(humidity)
        etWindSpeed.setText(windSpeed)

        // Update button
        btnUpdate.setOnClickListener {
            updateWeather()
        }

        // Cancel button
        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun updateWeather() {

        val location = etLocation.text.toString().trim()
        val temperature = etTemperature.text.toString().trim()
        val condition = etCondition.text.toString().trim()
        val humidity = etHumidity.text.toString().trim()
        val windSpeed = etWindSpeed.text.toString().trim()

        // Basic validation
        if (location.isEmpty()) {
            etLocation.error = "Please enter a location"
            return
        }

        if (temperature.isEmpty()) {
            etTemperature.error = "Please enter temperature"
            return
        }

        if (condition.isEmpty()) {
            etCondition.error = "Please enter weather condition"
            return
        }

        if (humidity.isEmpty()) {
            etHumidity.error = "Please enter humidity"
            return
        }

        if (windSpeed.isEmpty()) {
            etWindSpeed.error = "Please enter wind speed"
            return
        }

        // Make sure we have a valid record ID
        if (weatherId == -1) {
            Toast.makeText(
                this,
                "Unable to find weather record",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // Update database
        val result = databaseHelper.updateWeather(
            id = weatherId,
            location = location,
            temperature = temperature,
            condition = condition,
            humidity = humidity,
            windSpeed = windSpeed
        )

        if (result > 0) {

            Toast.makeText(
                this,
                "Weather updated successfully",
                Toast.LENGTH_SHORT
            ).show()

            finish()

        } else {

            Toast.makeText(
                this,
                "Failed to update weather",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}