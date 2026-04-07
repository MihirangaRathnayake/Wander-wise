package lk.nibm.kd.hdse251f.wanderwise.data.repository

import lk.nibm.kd.hdse251f.wanderwise.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaceRepository @Inject constructor(
    private val placeDao: PlaceDao
) {
    fun getAllPlaces(): Flow<List<Place>> = placeDao.getAllPlaces()

    fun searchPlaces(query: String): Flow<List<Place>> = placeDao.searchPlaces(query)

    fun getPlacesByCategory(category: String): Flow<List<Place>> = placeDao.getPlacesByCategory(category)

    suspend fun getPlaceById(id: Long): Place? = placeDao.getPlaceById(id)

    suspend fun insertPlace(place: Place): Long = placeDao.insertPlace(place)

    suspend fun updatePlace(place: Place) = placeDao.updatePlace(place)

    suspend fun deletePlace(place: Place) = placeDao.deletePlace(place)

    suspend fun seedIfEmpty() {
        val existing = placeDao.getAllPlaces().first()
        if (existing.isEmpty()) {
            PlaceSeedData.getDefaultPlaces().forEach { placeDao.insertPlace(it) }
        }
    }
}

