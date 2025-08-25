package com.example.weatherapp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.weatherapp.databinding.ActivityMainBinding
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*
import android.os.Build
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    val API = "26875ed8bc0f7440be4574fa37d5b6b5"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = android.graphics.Color.TRANSPARENT
        }

        fetchWeather("mumbai")

        binding.btnFetch.setOnClickListener {
            val city = binding.etCity.text.toString().trim()
            if (city.isNotEmpty()) {
                fetchWeather(city)
            }
        }

        val indianCities = listOf(
            "Mumbai",
            "Nashik",
            "New Delhi",
            "Kolkata",
            "Chennai",
            "Bengaluru",
            "Hyderabad",
            "Pune",
            "Ahmedabad",
            "Jaipur",
            "Lucknow",
            "Chandigarh",
            "Bhopal"
        )

//        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, indianCities)
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//        binding.spinnerCities.adapter = adapter

        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            indianCities
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.WHITE)   // Selected item text color
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.setTextColor(Color.WHITE)   // Dropdown list text color
                return view
            }
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCities.adapter = adapter


        binding.spinnerCities.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedCity = indianCities[position]
                fetchWeather(selectedCity)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun fetchWeather(cityName: String) {
        binding.loader.visibility = View.VISIBLE
        binding.mainContainer.visibility = View.GONE
        binding.errorText.visibility = View.GONE

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(WeatherService::class.java)

        service.getWeatherByCity(cityName, "metric", API)
            .enqueue(object : Callback<WeatherResponse> {
                override fun onResponse(
                    call: Call<WeatherResponse>,
                    response: Response<WeatherResponse>
                ) {
                    binding.loader.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        val data = response.body()!!

                        val updatedAtText = "Updated at: " +
                                SimpleDateFormat(
                                    "dd/MM/yyyy hh:mm a",
                                    Locale.ENGLISH
                                ).format(Date())

                        val temp = "${data.main.temp}°C"
                        val tempMin = "Min Temp: ${data.main.temp_min}°C"
                        val tempMax = "Max Temp: ${data.main.temp_max}°C"
                        val pressure = data.main.pressure.toString()
                        val humidity = data.main.humidity.toString()
                        val windSpeedKmh = (data.wind.speed * 3.6).toInt().toString() + "Km/h"

                        val sunrise = SimpleDateFormat(
                            "hh:mm a",
                            Locale.ENGLISH
                        ).format(Date(data.sys.sunrise * 1000))
                        val sunset = SimpleDateFormat(
                            "hh:mm a",
                            Locale.ENGLISH
                        ).format(Date(data.sys.sunset * 1000))

                        val address = "${data.name}, ${data.sys.country}"
                        val weatherDescription =
                            data.weather[0].description.replaceFirstChar { it.uppercaseChar() }

                        binding.address.text = address
                        binding.updatedAt.text = updatedAtText
                        binding.status.text = weatherDescription
                        binding.temp.text = temp
                        binding.tempMin.text = tempMin
                        binding.tempMax.text = tempMax
                        binding.sunrise.text = sunrise
                        binding.sunset.text = sunset
                        binding.wind.text = windSpeedKmh
                        binding.pressure.text = pressure
                        binding.humidity.text = humidity

                        binding.mainContainer.visibility = View.VISIBLE

                    } else {
                        binding.errorText.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                    binding.loader.visibility = View.GONE
                    binding.errorText.visibility = View.VISIBLE
                }
            })
    }
}
