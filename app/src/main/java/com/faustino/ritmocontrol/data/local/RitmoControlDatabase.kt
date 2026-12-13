package com.faustino.ritmocontrol.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CategoryEntity::class,
        TrackedActivityEntity::class,
        TimeEntryEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class RitmoControlDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun trackedActivityDao(): TrackedActivityDao
    abstract fun timeEntryDao(): TimeEntryDao
}
