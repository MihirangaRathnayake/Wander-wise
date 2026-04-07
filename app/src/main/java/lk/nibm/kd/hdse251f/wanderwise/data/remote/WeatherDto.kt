package lk.nibm.kd.hdse251f.wanderwise.data.remote

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val main: MainData,
    val weather: List<WeatherData>,
    val wind: WindData?,
    val clouds: CloudsData?,
    val visibility: Int?,
    val sys: SysData?,
    val name: String
)

data class MainData(
    val temp: Double,
    @SerializedName("feels_like") val feelsLike: Double,
    @SerializedName("temp_min") val tempMin: Double,
    @SerializedName("temp_max") val tempMax: Double,
    val humidity: Int,
    val pressure: Int
)

data class WeatherData(
    val description: String,
    val icon: String
)

data class WindData(
    val speed: Double,
    val deg: Int?
)

data class CloudsData(
    val all: Int
)

data class SysData(
    val sunrise: Long?,
    val sunset: Long?
)

