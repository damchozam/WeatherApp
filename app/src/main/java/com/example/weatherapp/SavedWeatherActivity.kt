package com.example.weatherapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SavedWeatherActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmptyMessage: TextView

    private lateinit var databaseHelper: WeatherDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_saved_weather)

        recyclerView = findViewById(R.id.recyclerViewSavedWeather)
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage)

        databaseHelper = WeatherDatabaseHelper(this)

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadSavedWeather()
    }

    private fun loadSavedWeather() {

        val weatherRecords =
            databaseHelper.getAllWeatherRecords()

        if (weatherRecords.isEmpty()) {

            tvEmptyMessage.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE

        } else {

            tvEmptyMessage.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE

            val adapter = WeatherAdapter(
                weatherRecords,

                // Edit
                { weatherRecord ->

                    val intent =
                        Intent(this, EditWeatherActivity::class.java)

                    intent.putExtra(
                        "WEATHER_ID",
                        weatherRecord.id
                    )

                    intent.putExtra(
                        "LOCATION",
                        weatherRecord.location
                    )

                    intent.putExtra(
                        "TEMPERATURE",
                        weatherRecord.temperature
                    )

                    intent.putExtra(
                        "CONDITION",
                        weatherRecord.condition
                    )

                    intent.putExtra(
                        "HUMIDITY",
                        weatherRecord.humidity
                    )

                    intent.putExtra(
                        "WIND_SPEED",
                        weatherRecord.windSpeed
                    )

                    startActivity(intent)
                },

                // Delete
                { weatherRecord ->

                    databaseHelper.deleteWeather(
                        weatherRecord.id
                    )

                    loadSavedWeather()
                }
            )

            recyclerView.adapter = adapter
        }
    }

    override fun onResume() {
        super.onResume()

        if (::databaseHelper.isInitialized) {
            loadSavedWeather()
        }
    }
}