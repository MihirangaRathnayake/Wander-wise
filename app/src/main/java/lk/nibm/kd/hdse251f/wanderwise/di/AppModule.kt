package lk.nibm.kd.hdse251f.wanderwise.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import lk.nibm.kd.hdse251f.wanderwise.data.local.*
import lk.nibm.kd.hdse251f.wanderwise.data.remote.WeatherApiService
import lk.nibm.kd.hdse251f.wanderwise.util.Constants
import lk.nibm.kd.hdse251f.wanderwise.util.dataStore
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // ─── Room ────────────────────────────────────────────
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WanderWiseDatabase {
        return Room.databaseBuilder(
            context,
            WanderWiseDatabase::class.java,
            Constants.DATABASE_NAME
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides fun provideTripDao(db: WanderWiseDatabase): TripDao = db.tripDao()
    @Provides fun providePlaceDao(db: WanderWiseDatabase): PlaceDao = db.placeDao()
    @Provides fun provideJournalEntryDao(db: WanderWiseDatabase): JournalEntryDao = db.journalEntryDao()
    @Provides fun provideUserProfileDao(db: WanderWiseDatabase): UserProfileDao = db.userProfileDao()
    @Provides fun provideItineraryDayDao(db: WanderWiseDatabase): ItineraryDayDao = db.itineraryDayDao()
    @Provides fun provideItineraryItemDao(db: WanderWiseDatabase): ItineraryItemDao = db.itineraryItemDao()
    @Provides fun provideReviewDao(db: WanderWiseDatabase): ReviewDao = db.reviewDao()

    // ─── Retrofit / Weather ──────────────────────────────
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideWeatherApiService(client: OkHttpClient): WeatherApiService {
        return Retrofit.Builder()
            .baseUrl(Constants.WEATHER_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }

    // ─── DataStore ───────────────────────────────────────
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }
}
