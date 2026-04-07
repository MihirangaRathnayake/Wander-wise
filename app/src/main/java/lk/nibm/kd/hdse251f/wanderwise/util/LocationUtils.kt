package lk.nibm.kd.hdse251f.wanderwise.util

import kotlin.math.*

data class NamedLocation(val name: String, val lat: Double, val lng: Double)

object LocationUtils {
    // Default Kandy coordinates
    const val KANDY_LAT = 7.2906
    const val KANDY_LNG = 80.6337

    val POPULAR_LOCATIONS = listOf(
        NamedLocation("Kandy", 7.2906, 80.6337),
        NamedLocation("Colombo", 6.9271, 79.8612),
        NamedLocation("Galle", 6.0535, 80.2210),
        NamedLocation("Ella", 6.8667, 81.0466),
        NamedLocation("Sigiriya", 7.9570, 80.7603),
        NamedLocation("Nuwara Eliya", 6.9497, 80.7891),
        NamedLocation("Anuradhapura", 8.3114, 80.4037),
        NamedLocation("Polonnaruwa", 7.9403, 81.0188),
        NamedLocation("Trincomalee", 8.5874, 81.2152),
        NamedLocation("Jaffna", 9.6615, 80.0255),
        NamedLocation("Mirissa", 5.9485, 80.4528),
        NamedLocation("Unawatuna", 6.0174, 80.2491),
        NamedLocation("Dambulla", 7.8742, 80.6511),
        NamedLocation("Hikkaduwa", 6.1395, 80.1063),
        NamedLocation("Bentota", 6.4213, 79.9978),
        NamedLocation("Arugam Bay", 6.8406, 81.8364),
        NamedLocation("Yala", 6.3728, 81.5169),
        NamedLocation("Horton Plains", 6.8018, 80.8104),
        NamedLocation("Adam's Peak", 6.8093, 80.4994),
        NamedLocation("Negombo", 7.2094, 79.8385),
        NamedLocation("Matara", 5.9549, 80.5550),
        NamedLocation("Tangalle", 6.0224, 80.7918),
        NamedLocation("Batticaloa", 7.7310, 81.6747),
        NamedLocation("Pinnawala", 7.3005, 80.3854),
    )

    /**
     * Calculate distance between two coordinates using the Haversine formula.
     * @return distance in kilometers
     */
    fun haversineDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun formatDistance(distanceKm: Double): String {
        return if (distanceKm < 1) {
            "${(distanceKm * 1000).toInt()} m"
        } else {
            "%.1f km".format(distanceKm)
        }
    }
}

