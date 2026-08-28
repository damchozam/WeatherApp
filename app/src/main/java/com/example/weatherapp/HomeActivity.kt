package com.example.weatherapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var tvLocation: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvCondition: TextView
    private lateinit var tvHumidity: TextView
    private lateinit var tvWindSpeed: TextView
    private lateinit var ivWeatherIcon: ImageView

    private lateinit var btnRefresh: Button
    private lateinit var btnSaveWeather: Button
    private lateinit var btnShareWeather: Button
    private lateinit var btnSettings: Button

    private lateinit var tvSavedTab: TextView

    private lateinit var weatherPreferences: WeatherPreferences

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineLocationGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseLocationGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineLocationGranted || coarseLocationGranted) {
                getCurrentLocation()
            } else {
                Toast.makeText(
                    this,
                    "Location permission is required for weather updates",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_home)

        // SharedPreferences
        weatherPreferences = WeatherPreferences(this)

        // Weather views
        tvLocation = findViewById(R.id.tvLocation)
        tvTemperature = findViewById(R.id.tvTemperature)
        tvCondition = findViewById(R.id.tvCondition)
        tvHumidity = findViewById(R.id.tvHumidity)
        tvWindSpeed = findViewById(R.id.tvWindSpeed)
        ivWeatherIcon = findViewById(R.id.ivWeatherIcon)

        // Buttons
        btnRefresh = findViewById(R.id.btnRefresh)
        btnSaveWeather = findViewById(R.id.btnSaveWeather)
        btnShareWeather = findViewById(R.id.btnShareWeather)
        btnSettings = findViewById(R.id.btnSettings)

        // Saved tab
        tvSavedTab = findViewById(R.id.tvSavedTab)

        // Refresh
        btnRefresh.setOnClickListener {
            getCurrentLocation()
        }

        // Save
        btnSaveWeather.setOnClickListener {
            saveCurrentWeather()
        }

        // Share
        btnShareWeather.setOnClickListener {
            shareWeather()
        }

        // SETTINGS
        btnSettings.setOnClickListener {
            showTemperatureUnitDialog()
        }

        // Saved Weather
        tvSavedTab.setOnClickListener {
            val intent = Intent(
                this,
                SavedWeatherActivity::class.java
            )
            startActivity(intent)
        }

        // Location service
        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        // Check permission
        checkLocationPermission()
    }

    private fun checkLocationPermission() {

        val fineLocation =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (fineLocation || coarseLocation) {
            getCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getCurrentLocation() {

        val fineLocation =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (!fineLocation && !coarseLocation) {
            return
        }

        tvCondition.text = "Loading weather..."

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    val latitude = location.latitude
                    val longitude = location.longitude

                    getWeather(latitude, longitude)

                } else {

                    tvLocation.text = "📍 Location unavailable"

                    Toast.makeText(
                        this,
                        "Could not get your location",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener {

                tvLocation.text = "📍 Location unavailable"

                Toast.makeText(
                    this,
                    "Unable to get location",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun getWeather(
        latitude: Double,
        longitude: Double
    ) {

        tvCondition.text = "Loading weather..."
        tvTemperature.text = "--°C"
        tvHumidity.text = "--%"
        tvWindSpeed.text = "-- m/s"

        val apiKey = ApiKeyProvider.getApiKey()

        RetrofitClient.weatherApi
            .getCurrentWeather(
                latitude = latitude,
                longitude = longitude,
                apiKey = apiKey
            )
            .enqueue(object : Callback<WeatherResponse> {

                override fun onResponse(
                    call: Call<WeatherResponse>,
                    response: Response<WeatherResponse>
                ) {

                    if (
                        response.isSuccessful &&
                        response.body() != null
                    ) {

                        val weather = response.body()!!

                        tvLocation.text =
                            "📍 ${weather.name}"

                        tvTemperature.text =
                            "${weather.main.temp.toInt()}°C"

                        tvCondition.text =
                            weather.weather[0].description
                                .replaceFirstChar {
                                    it.uppercase()
                                }

                        tvHumidity.text =
                            "${weather.main.humidity}%"

                        tvWindSpeed.text =
                            "${weather.wind.speed} m/s"

                    } else {

                        tvCondition.text =
                            "Weather unavailable"

                        Toast.makeText(
                            this@HomeActivity,
                            "Could not retrieve weather data",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<WeatherResponse>,
                    t: Throwable
                ) {

                    tvCondition.text =
                        "Weather unavailable"

                    Toast.makeText(
                        this@HomeActivity,
                        "Unable to connect to weather service",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    // Save weather
    private fun saveCurrentWeather() {

        val location =
            tvLocation.text.toString()

        val temperature =
            tvTemperature.text.toString()

        val condition =
            tvCondition.text.toString()

        val humidity =
            tvHumidity.text.toString()

        val windSpeed =
            tvWindSpeed.text.toString()

        if (
            temperature == "--°C" ||
            condition == "Loading weather..." ||
            condition == "Weather unavailable"
        ) {

            Toast.makeText(
                this,
                "Please wait for the weather to load",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val date =
            SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
            ).format(Date())

        val databaseHelper =
            WeatherDatabaseHelper(this)

        val result =
            databaseHelper.insertWeather(
                location = location,
                temperature = temperature,
                condition = condition,
                humidity = humidity,
                windSpeed = windSpeed,
                date = date
            )

        if (result != -1L) {

            Toast.makeText(
                this,
                "Weather saved successfully",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            Toast.makeText(
                this,
                "Failed to save weather",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Share weather
    private fun shareWeather() {

        val location =
            tvLocation.text.toString()

        val temperature =
            tvTemperature.text.toString()

        val condition =
            tvCondition.text.toString()

        val humidity =
            tvHumidity.text.toString()

        val windSpeed =
            tvWindSpeed.text.toString()

        if (
            temperature == "--°C" ||
            condition == "Loading weather..." ||
            condition == "Weather unavailable"
        ) {

            Toast.makeText(
                this,
                "Please wait for the weather to load",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val shareText = """
            Weather Update
            
            $location
            Temperature: $temperature
            Condition: $condition
            Humidity: $humidity
            Wind Speed: $windSpeed
        """.trimIndent()

        val shareIntent =
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    shareText
                )
            }

        startActivity(
            Intent.createChooser(
                shareIntent,
                "Share Weather"
            )
        )
    }

    // Temperature settings
    private fun showTemperatureUnitDialog() {

        val units = arrayOf(
            "Celsius",
            "Fahrenheit"
        )

        val currentUnit =
            weatherPreferences.getTemperatureUnit()

        val selectedIndex =
            if (currentUnit == "Fahrenheit") {
                1
            } else {
                0
            }

        AlertDialog.Builder(this)
            .setTitle("Temperature Unit")
            .setSingleChoiceItems(
                units,
                selectedIndex
            ) { dialog, which ->

                val selectedUnit =
                    units[which]

                weatherPreferences.saveTemperatureUnit(
                    selectedUnit
                )

                Toast.makeText(
                    this,
                    "$selectedUnit selected",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }
            .setNegativeButton(
                "Cancel",
                null
            )
            .show()
    }
}
