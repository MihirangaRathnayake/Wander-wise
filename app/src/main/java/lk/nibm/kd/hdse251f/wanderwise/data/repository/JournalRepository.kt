package lk.nibm.kd.hdse251f.wanderwise.data.repository

import lk.nibm.kd.hdse251f.wanderwise.data.local.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalRepository @Inject constructor(
    private val journalEntryDao: JournalEntryDao
) {
    fun getEntriesByTrip(tripId: Long): Flow<List<JournalEntry>> =
        journalEntryDao.getEntriesByTrip(tripId)

    fun getEntriesByDate(date: String): Flow<List<JournalEntry>> =
        journalEntryDao.getEntriesByDate(date)

    suspend fun getEntryById(id: Long): JournalEntry? =
        journalEntryDao.getEntryById(id)

    suspend fun insertEntry(entry: JournalEntry): Long =
        journalEntryDao.insertEntry(entry)

    suspend fun updateEntry(entry: JournalEntry) =
        journalEntryDao.updateEntry(entry)

    suspend fun deleteEntry(entry: JournalEntry) =
        journalEntryDao.deleteEntry(entry)

    fun searchEntries(tripId: Long, query: String): Flow<List<JournalEntry>> =
        journalEntryDao.searchEntries(tripId, query)
}
