package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalEntryDao {
    @Query("SELECT * FROM journal_entries WHERE tripId = :tripId ORDER BY dateTime DESC")
    fun getEntriesByTrip(tripId: Long): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries WHERE dateTime LIKE :date || '%' ORDER BY dateTime DESC")
    fun getEntriesByDate(date: String): Flow<List<JournalEntry>>

    @Query("""
        SELECT * FROM journal_entries WHERE tripId = :tripId 
        AND (text LIKE '%' || :query || '%' OR locationName LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%')
        ORDER BY dateTime DESC
    """)
    fun searchEntries(tripId: Long, query: String): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): JournalEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: JournalEntry): Long

    @Update
    suspend fun updateEntry(entry: JournalEntry)

    @Delete
    suspend fun deleteEntry(entry: JournalEntry)
}
