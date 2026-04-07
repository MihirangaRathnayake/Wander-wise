package lk.nibm.kd.hdse251f.wanderwise.data.repository

import lk.nibm.kd.hdse251f.wanderwise.data.local.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewRepository @Inject constructor(
    private val reviewDao: ReviewDao,
    private val placeDao: PlaceDao
) {
    fun getReviewsByPlace(placeId: Long): Flow<List<Review>> = reviewDao.getReviewsByPlace(placeId)

    suspend fun insertReview(review: Review): Long {
        val id = reviewDao.insertReview(review)
        refreshPlaceRating(review.placeId)
        return id
    }

    suspend fun deleteReview(review: Review) {
        reviewDao.deleteReview(review)
        refreshPlaceRating(review.placeId)
    }

    private suspend fun refreshPlaceRating(placeId: Long) {
        val avg = reviewDao.getAverageRating(placeId) ?: 0f
        val count = reviewDao.getReviewCount(placeId)
        val place = placeDao.getPlaceById(placeId)
        place?.let {
            placeDao.updatePlace(it.copy(averageRating = avg, reviewCount = count))
        }
    }
}

