package com.faustino.ritmocontrol.di

import android.content.Context
import androidx.room.Room
import com.faustino.ritmocontrol.data.local.CategoryDao
import com.faustino.ritmocontrol.data.local.MIGRATION_1_2
import com.faustino.ritmocontrol.data.local.RitmoControlDatabase
import com.faustino.ritmocontrol.data.local.TimeEntryDao
import com.faustino.ritmocontrol.data.local.TrackedActivityDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "ritmo_control.db"

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RitmoControlDatabase =
        Room.databaseBuilder(
            context,
            RitmoControlDatabase::class.java,
            DATABASE_NAME
        )
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideCategoryDao(database: RitmoControlDatabase): CategoryDao =
        database.categoryDao()

    @Provides
    fun provideTrackedActivityDao(database: RitmoControlDatabase): TrackedActivityDao =
        database.trackedActivityDao()

    @Provides
    fun provideTimeEntryDao(database: RitmoControlDatabase): TimeEntryDao =
        database.timeEntryDao()
}
