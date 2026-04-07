package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "places")
data class Place(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val lat: Double,
    val lng: Double,
    val category: String,
    val imageUri: String? = null,
    val address: String = "",
    val openingTime: String? = null,
    val closingTime: String? = null,
    val safetyInfo: String? = null,
    val localPhrases: String? = null,
    val dressCode: String? = null,
    val transportInfo: String? = null,
    val averageRating: Float = 0f,
    val reviewCount: Int = 0
)

