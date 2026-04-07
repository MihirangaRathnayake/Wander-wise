package lk.nibm.kd.hdse251f.wanderwise.data.repository

import lk.nibm.kd.hdse251f.wanderwise.data.remote.WeatherApiService
import lk.nibm.kd.hdse251f.wanderwise.data.remote.WeatherResponse
import lk.nibm.kd.hdse251f.wanderwise.domain.model.Weather
import lk.nibm.kd.hdse251f.wanderwise.util.NetworkMonitor
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val api: WeatherApiService,
    private val networkMonitor: NetworkMonitor
) {
    suspend fun getWeather(lat: Double, lon: Double, apiKey: String): Result<Weather> {
        if (!networkMonitor.isConnected()) {
            return Result.failure(Exception("No network connection. Please check your internet and try again."))
        }
        return try {
            val response = api.getCurrentWeather(lat, lon, apiKey)
            Result.success(response.toDomain())
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("No network connection. Please check your internet and try again."))
        } catch (e: UnknownHostException) {
            Result.failure(Exception("No network connection. Please check your internet and try again."))
        } catch (e: java.io.IOException) {
            Result.failure(Exception("No network connection. Please check your internet and try again."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Failed to load weather"))
        }
    }

    private fun WeatherResponse.toDomain(): Weather {
        return Weather(
            temperature = main.temp,
            feelsLike = main.feelsLike,
            tempMin = main.tempMin,
            tempMax = main.tempMax,
            humidity = main.humidity,
            pressure = main.pressure,
            description = weather.firstOrNull()?.description ?: "N/A",
            iconCode = weather.firstOrNull()?.icon ?: "01d",
            cityName = name,
            windSpeed = wind?.speed ?: 0.0,
            windDeg = wind?.deg ?: 0,
            visibility = visibility ?: 10000,
            cloudiness = clouds?.all ?: 0,
            sunrise = sys?.sunrise ?: 0L,
            sunset = sys?.sunset ?: 0L
        )
    }
}
