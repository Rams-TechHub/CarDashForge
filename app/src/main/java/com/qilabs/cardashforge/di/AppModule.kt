package com.qilabs.cardashforge.di

import android.content.Context
import com.qilabs.cardashforge.domain.repository.AppsRepository
import com.qilabs.cardashforge.domain.repository.CanBusRepository
import com.qilabs.cardashforge.domain.repository.MediaRepository
import com.qilabs.cardashforge.domain.repository.ObdRepository
import com.qilabs.cardashforge.domain.repository.TripRepository
import com.qilabs.cardashforge.domain.repository.WeatherRepository
import com.qilabs.cardashforge.data.repository.AndroidAppsRepository
import com.qilabs.cardashforge.data.repository.BluetoothObdRepository
import com.qilabs.cardashforge.data.repository.McuCanBusRepository
import androidx.room.Room
import com.qilabs.cardashforge.data.repository.LocationTripRepository
import com.qilabs.cardashforge.data.trip.TripDao
import com.qilabs.cardashforge.data.trip.TripDatabase
import com.qilabs.cardashforge.data.repository.MediaSessionRepository
import com.qilabs.cardashforge.data.repository.OpenWeatherMapRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideAppsRepository(@ApplicationContext context: Context): AppsRepository =
        AndroidAppsRepository(context)

    @Singleton
    @Provides
    fun provideTripDatabase(@ApplicationContext context: Context): TripDatabase {
        return Room.databaseBuilder(
            context,
            TripDatabase::class.java,
            "trip_database"
        ).build()
    }

    @Singleton
    @Provides
    fun provideTripDao(tripDatabase: TripDatabase): TripDao {
        return tripDatabase.tripDao()
    }

    @Provides
    @Singleton
    fun provideTripRepository(@ApplicationContext context: Context, tripDao: TripDao): TripRepository =
        LocationTripRepository(context, tripDao)

    @Provides
    @Singleton
    fun provideObdRepository(@ApplicationContext context: Context): ObdRepository =
        BluetoothObdRepository(context)

    @Provides
    @Singleton
    fun provideMediaRepository(@ApplicationContext context: Context): MediaRepository =
        MediaSessionRepository(context)

    @Provides
    @Singleton
    fun provideWeatherRepository(
        @ApplicationContext context: Context,
        preferencesRepository: com.qilabs.cardashforge.data.preferences.AppPreferencesRepository
    ): WeatherRepository = OpenWeatherMapRepository(context, preferencesRepository)

    @Provides
    @Singleton
    fun provideCanBusRepository(@ApplicationContext context: Context): CanBusRepository =
        McuCanBusRepository(context)
}
