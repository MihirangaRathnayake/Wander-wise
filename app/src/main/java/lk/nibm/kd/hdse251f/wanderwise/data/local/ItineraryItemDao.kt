package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ItineraryItemDao {
    @Query("SELECT * FROM itinerary_items WHERE dayId = :dayId ORDER BY sortOrder ASC")
    fun getItemsByDay(dayId: Long): Flow<List<ItineraryItem>>

    @Query("SELECT * FROM itinerary_items WHERE id = :id")
    suspend fun getItemById(id: Long): ItineraryItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItineraryItem): Long

    @Update
    suspend fun updateItem(item: ItineraryItem)

    @Delete
    suspend fun deleteItem(item: ItineraryItem)

    @Query("SELECT SUM(estimatedCost) FROM itinerary_items WHERE dayId = :dayId")
    suspend fun getDayCostTotal(dayId: Long): Double?

    @Query("""
        SELECT SUM(ii.estimatedCost) FROM itinerary_items ii
        INNER JOIN itinerary_days id ON ii.dayId = id.id
        WHERE id.tripId = :tripId
    """)
    suspend fun getTripCostTotal(tripId: Long): Double?
}

