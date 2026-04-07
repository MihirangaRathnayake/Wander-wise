package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE placeId = :placeId ORDER BY dateTime DESC")
    fun getReviewsByPlace(placeId: Long): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE id = :id")
    suspend fun getReviewById(id: Long): Review?

    @Query("SELECT AVG(rating) FROM reviews WHERE placeId = :placeId")
    suspend fun getAverageRating(placeId: Long): Float?

    @Query("SELECT COUNT(*) FROM reviews WHERE placeId = :placeId")
    suspend fun getReviewCount(placeId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review): Long

    @Update
    suspend fun updateReview(review: Review)

    @Delete
    suspend fun deleteReview(review: Review)
}

