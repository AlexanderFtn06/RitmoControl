package com.faustino.ritmocontrol.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.faustino.ritmocontrol.activities.data.TrackedActivityDao
import com.faustino.ritmocontrol.activities.data.TrackedActivityEntity
import com.faustino.ritmocontrol.timer.data.TimeEntryDao
import com.faustino.ritmocontrol.timer.data.TimeEntryEntity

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
