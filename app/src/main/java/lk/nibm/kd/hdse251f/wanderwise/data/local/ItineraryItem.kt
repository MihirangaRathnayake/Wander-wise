package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "itinerary_items",
    foreignKeys = [
        ForeignKey(
            entity = ItineraryDay::class,
            parentColumns = ["id"],
            childColumns = ["dayId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("dayId")]
)
data class ItineraryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayId: Long,
    val placeId: Long? = null,
    val title: String,
    val type: String = "ATTRACTION",  // MUST_SEE, OPTIONAL, RESTAURANT, TRANSPORT, ATTRACTION
    val startTime: String? = null,
    val endTime: String? = null,
    val estimatedCost: Double? = null,
    val notes: String = "",
    val sortOrder: Int = 0
)

