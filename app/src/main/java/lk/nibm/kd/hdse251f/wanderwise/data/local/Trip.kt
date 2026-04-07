package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val startDate: String,
    val endDate: String,
    val baseLat: Double,
    val baseLng: Double,
    val coverImageUri: String? = null,
    val totalBudget: Double? = null,
    val currency: String = "LKR"
)

