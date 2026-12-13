package com.faustino.ritmocontrol.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.Flow

@Dao
interface TimeEntryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: TimeEntryEntity)

    @Update
    suspend fun update(entry: TimeEntryEntity)

    @Query("DELETE FROM time_entries WHERE id = :id")
    suspend fun deleteById(id: UUID)

    @Query("SELECT * FROM time_entries WHERE endTime IS NULL LIMIT 1")
    suspend fun getActive(): TimeEntryEntity?

    @Query("SELECT * FROM time_entries WHERE endTime IS NULL LIMIT 1")
    fun observeActive(): Flow<TimeEntryEntity?>

    @Query(
        "SELECT * FROM time_entries WHERE endTime IS NOT NULL " +
            "ORDER BY startTime DESC"
    )
    fun observeCompleted(): Flow<List<TimeEntryEntity>>

    @Query("SELECT * FROM time_entries WHERE id = :id")
    suspend fun getById(id: UUID): TimeEntryEntity?

    @Query("UPDATE time_entries SET endTime = :endTime WHERE id = :id")
    suspend fun finish(id: UUID, endTime: Instant)

    @Query(
        "UPDATE time_entries SET endTime = MAX(:endTime, startTime) " +
            "WHERE endTime IS NULL"
    )
    suspend fun finishActive(endTime: Instant)

    @Query(
        """
        SELECT * FROM time_entries
        WHERE startTime < :end AND (endTime IS NULL OR endTime > :start)
        ORDER BY startTime
        """
    )
    fun observeOverlapping(start: Instant, end: Instant): Flow<List<TimeEntryEntity>>

    @Query(
        """
        SELECT * FROM time_entries
        WHERE startTime < :end AND (endTime IS NULL OR endTime > :start)
        ORDER BY startTime
        """
    )
    suspend fun getOverlapping(start: Instant, end: Instant): List<TimeEntryEntity>
}
