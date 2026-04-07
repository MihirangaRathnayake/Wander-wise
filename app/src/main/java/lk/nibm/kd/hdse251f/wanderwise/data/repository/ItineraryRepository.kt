package lk.nibm.kd.hdse251f.wanderwise.data.repository

import lk.nibm.kd.hdse251f.wanderwise.data.local.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItineraryRepository @Inject constructor(
    private val dayDao: ItineraryDayDao,
    private val itemDao: ItineraryItemDao
) {
    fun getDaysByTrip(tripId: Long): Flow<List<ItineraryDay>> = dayDao.getDaysByTrip(tripId)

    suspend fun getDayById(id: Long): ItineraryDay? = dayDao.getDayById(id)

    suspend fun insertDay(day: ItineraryDay): Long = dayDao.insertDay(day)

    suspend fun updateDay(day: ItineraryDay) = dayDao.updateDay(day)

    suspend fun deleteDay(day: ItineraryDay) = dayDao.deleteDay(day)

    fun getItemsByDay(dayId: Long): Flow<List<ItineraryItem>> = itemDao.getItemsByDay(dayId)

    suspend fun getItemById(id: Long): ItineraryItem? = itemDao.getItemById(id)

    suspend fun insertItem(item: ItineraryItem): Long = itemDao.insertItem(item)

    suspend fun updateItem(item: ItineraryItem) = itemDao.updateItem(item)

    suspend fun deleteItem(item: ItineraryItem) = itemDao.deleteItem(item)

    suspend fun getDayCostTotal(dayId: Long): Double = itemDao.getDayCostTotal(dayId) ?: 0.0

    suspend fun getTripCostTotal(tripId: Long): Double = itemDao.getTripCostTotal(tripId) ?: 0.0
}

