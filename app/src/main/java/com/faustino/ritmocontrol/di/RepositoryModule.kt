package com.faustino.ritmocontrol.di

import com.faustino.ritmocontrol.data.repository.CategoryRepositoryImpl
import com.faustino.ritmocontrol.data.repository.TimeEntryRepositoryImpl
import com.faustino.ritmocontrol.data.repository.TrackedActivityRepositoryImpl
import com.faustino.ritmocontrol.domain.CategoryRepository
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        implementation: CategoryRepositoryImpl
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindTrackedActivityRepository(
        implementation: TrackedActivityRepositoryImpl
    ): TrackedActivityRepository

    @Binds
    @Singleton
    abstract fun bindTimeEntryRepository(
        implementation: TimeEntryRepositoryImpl
    ): TimeEntryRepository
}
