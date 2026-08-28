package com.example.weatherapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class WeatherDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "WeatherApp.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_WEATHER = "weather_records"

        private const val COLUMN_ID = "id"
        private const val COLUMN_LOCATION = "location"
        private const val COLUMN_TEMPERATURE = "temperature"
        private const val COLUMN_CONDITION = "condition"
        private const val COLUMN_HUMIDITY = "humidity"
        private const val COLUMN_WIND_SPEED = "wind_speed"
        private const val COLUMN_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createTable = """
            CREATE TABLE $TABLE_WEATHER (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_LOCATION TEXT,
                $COLUMN_TEMPERATURE TEXT,
                $COLUMN_CONDITION TEXT,
                $COLUMN_HUMIDITY TEXT,
                $COLUMN_WIND_SPEED TEXT,
                $COLUMN_DATE TEXT
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WEATHER")
        onCreate(db)
    }

    // Save weather record
    fun insertWeather(
        location: String,
        temperature: String,
        condition: String,
        humidity: String,
        windSpeed: String,
        date: String
    ): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put(COLUMN_LOCATION, location)
            put(COLUMN_TEMPERATURE, temperature)
            put(COLUMN_CONDITION, condition)
            put(COLUMN_HUMIDITY, humidity)
            put(COLUMN_WIND_SPEED, windSpeed)
            put(COLUMN_DATE, date)
        }

        return db.insert(TABLE_WEATHER, null, values)
    }

    // Get all saved weather records
    fun getAllWeatherRecords(): ArrayList<WeatherRecord> {

        val records = ArrayList<WeatherRecord>()

        val db = readableDatabase

        val cursor = db.query(
            TABLE_WEATHER,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_ID DESC"
        )

        if (cursor.moveToFirst()) {

            do {

                val record = WeatherRecord(
                    id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(COLUMN_ID)
                    ),

                    location = cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_LOCATION)
                    ),

                    temperature = cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_TEMPERATURE)
                    ),

                    condition = cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_CONDITION)
                    ),

                    humidity = cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_HUMIDITY)
                    ),

                    windSpeed = cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_WIND_SPEED)
                    ),

                    date = cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_DATE)
                    )
                )

                records.add(record)

            } while (cursor.moveToNext())
        }

        cursor.close()

        return records
    }

    // Delete a weather record
    fun deleteWeather(id: Int): Int {

        val db = writableDatabase

        return db.delete(
            TABLE_WEATHER,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    // Update a saved weather record
    fun updateWeather(
        id: Int,
        location: String,
        temperature: String,
        condition: String,
        humidity: String,
        windSpeed: String
    ): Int {

        val db = writableDatabase

        val values = ContentValues().apply {
            put(COLUMN_LOCATION, location)
            put(COLUMN_TEMPERATURE, temperature)
            put(COLUMN_CONDITION, condition)
            put(COLUMN_HUMIDITY, humidity)
            put(COLUMN_WIND_SPEED, windSpeed)
        }

        return db.update(
            TABLE_WEATHER,
            values,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }
}