package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ItineraryDayDao {
    @Query("SELECT * FROM itinerary_days WHERE tripId = :tripId ORDER BY dayNumber ASC")
    fun getDaysByTrip(tripId: Long): Flow<List<ItineraryDay>>

    @Query("SELECT * FROM itinerary_days WHERE id = :id")
    suspend fun getDayById(id: Long): ItineraryDay?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDay(day: ItineraryDay): Long

    @Update
    suspend fun updateDay(day: ItineraryDay)

    @Delete
    suspend fun deleteDay(day: ItineraryDay)

    @Query("DELETE FROM itinerary_days WHERE tripId = :tripId")
    suspend fun deleteAllDaysForTrip(tripId: Long)
}

