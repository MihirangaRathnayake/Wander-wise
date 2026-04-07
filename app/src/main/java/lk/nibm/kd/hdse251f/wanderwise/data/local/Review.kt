package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reviews",
    foreignKeys = [
        ForeignKey(
            entity = Place::class,
            parentColumns = ["id"],
            childColumns = ["placeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("placeId")]
)
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: Long,
    val userEmail: String,
    val rating: Float,
    val comment: String,
    val dateTime: String
)

