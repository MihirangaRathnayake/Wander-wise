package lk.nibm.kd.hdse251f.wanderwise.domain.model

data class Weather(
    val temperature: Double,
    val feelsLike: Double,
    val tempMin: Double,
    val tempMax: Double,
    val humidity: Int,
    val pressure: Int,
    val description: String,
    val iconCode: String,
    val cityName: String,
    val windSpeed: Double,
    val windDeg: Int,
    val visibility: Int,       // metres
    val cloudiness: Int,       // percentage
    val sunrise: Long,         // unix timestamp
    val sunset: Long           // unix timestamp
) {
    val iconUrl: String
        get() = "https://openweathermap.org/img/wn/${iconCode}@4x.png"

    val windDirection: String
        get() {
            val directions = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
            val index = ((windDeg + 22.5) / 45.0).toInt() % 8
            return directions[index]
        }

    val visibilityKm: String
        get() = "%.1f km".format(visibility / 1000.0)
}
