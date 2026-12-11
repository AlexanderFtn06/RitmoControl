package com.faustino.ritmocontrol.activities.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import java.util.UUID
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackedActivityDao {

    @Query("SELECT * FROM tracked_activities WHERE isArchived = 0 ORDER BY name COLLATE NOCASE")
    fun observeActive(): Flow<List<TrackedActivityEntity>>

    @Query("SELECT * FROM tracked_activities ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<TrackedActivityEntity>>

    @Query("SELECT * FROM tracked_activities WHERE id = :id")
    suspend fun getById(id: UUID): TrackedActivityEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(activity: TrackedActivityEntity)

    @Update
    suspend fun update(activity: TrackedActivityEntity)

    @Query("UPDATE tracked_activities SET isArchived = :isArchived WHERE id = :id")
    suspend fun setArchived(id: UUID, isArchived: Boolean)
}
