package com.example.weatherapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WeatherAdapter(
    private val weatherList: ArrayList<WeatherRecord>,
    private val onEditClick: (WeatherRecord) -> Unit,
    private val onDeleteClick: (WeatherRecord) -> Unit
) : RecyclerView.Adapter<WeatherAdapter.WeatherViewHolder>() {

    class WeatherViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvLocation: TextView =
            itemView.findViewById(R.id.tvSavedLocation)

        val tvTemperature: TextView =
            itemView.findViewById(R.id.tvSavedTemperature)

        val tvCondition: TextView =
            itemView.findViewById(R.id.tvSavedCondition)

        val tvHumidity: TextView =
            itemView.findViewById(R.id.tvSavedHumidity)

        val tvWind: TextView =
            itemView.findViewById(R.id.tvSavedWind)

        val tvDate: TextView =
            itemView.findViewById(R.id.tvSavedDate)

        val btnEdit: Button =
            itemView.findViewById(R.id.btnEditWeather)

        val btnDelete: Button =
            itemView.findViewById(R.id.btnDeleteWeather)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WeatherViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_saved_weather,
                parent,
                false
            )

        return WeatherViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: WeatherViewHolder,
        position: Int
    ) {

        val weather = weatherList[position]

        holder.tvLocation.text = weather.location

        holder.tvTemperature.text =
            "Temperature: ${weather.temperature}"

        holder.tvCondition.text =
            "Condition: ${weather.condition}"

        holder.tvHumidity.text =
            "Humidity: ${weather.humidity}"

        holder.tvWind.text =
            "Wind: ${weather.windSpeed}"

        holder.tvDate.text =
            "Saved: ${weather.date}"

        holder.btnEdit.setOnClickListener {
            onEditClick(weather)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(weather)
        }
    }

    override fun getItemCount(): Int {
        return weatherList.size
    }
}