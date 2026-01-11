package com.example.weatherforecast

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect // Import this
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Setup Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(WeatherApi::class.java)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val weatherText = remember { mutableStateOf("Loading...") }

                    // FIXED: Use LaunchedEffect to run this only once when the screen loads
                    LaunchedEffect(Unit) {
                        // 2. Prepare the call (Replace 'YOUR_API_KEY' with your actual key)
                        val call = api.getWeather("laikipia", "21a42150e5ed7ed16002408637c51850")

                        call.enqueue(object : Callback<WeatherResponse> {
                            override fun onResponse(
                                call: Call<WeatherResponse>,
                                response: Response<WeatherResponse>
                            ) {
                                if (response.isSuccessful) {
                                    val weather = response.body()
                                    weatherText.value = "City: ${weather?.name}\nTemp: ${weather?.main?.temp}°C"
                                } else {
                                    weatherText.value = "Error: ${response.code()}"
                                    Log.e("WeatherError", "Code: ${response.code()} Message: ${response.message()}")
                                }
                            }

                            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                                weatherText.value = "Failure: ${t.localizedMessage}"
                                Log.e("WeatherError", t.message.toString())
                            }
                        })
                    }

                    WeatherScreen(weatherText.value)
                }
            }
        }
    }
}

@Composable
fun WeatherScreen(weatherInfo: String) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Weather Forecast", style = MaterialTheme.typography.headlineMedium)
        Text(text = weatherInfo, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 16.dp))
    }
}
