package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        Trip::class,
        Place::class,
        JournalEntry::class,
        ItineraryDay::class,
        ItineraryItem::class,
        Review::class
    ],
    version = 4,
    exportSchema = true
)
abstract class WanderWiseDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun placeDao(): PlaceDao
    abstract fun journalEntryDao(): JournalEntryDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun itineraryDayDao(): ItineraryDayDao
    abstract fun itineraryItemDao(): ItineraryItemDao
    abstract fun reviewDao(): ReviewDao
}

