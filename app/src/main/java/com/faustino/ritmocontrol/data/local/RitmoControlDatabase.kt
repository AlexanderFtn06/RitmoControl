package com.faustino.ritmocontrol.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        TrackedActivityEntity::class,
        TimeEntryEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class RitmoControlDatabase : RoomDatabase() {
    abstract fun trackedActivityDao(): TrackedActivityDao
    abstract fun timeEntryDao(): TimeEntryDao
}
