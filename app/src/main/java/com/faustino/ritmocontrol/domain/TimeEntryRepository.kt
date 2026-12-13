package com.faustino.ritmocontrol.domain

import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.Flow

interface TimeEntryRepository {

    fun observeActive(): Flow<TimeEntry?>

    fun observeCompleted(): Flow<List<TimeEntry>>

    fun observeOverlapping(start: Instant, end: Instant): Flow<List<TimeEntry>>

    suspend fun getById(id: UUID): TimeEntry?

    suspend fun start(activityId: UUID, at: Instant): TimeEntry

    suspend fun stop(at: Instant): TimeEntry?

    suspend fun create(activityId: UUID, start: Instant, end: Instant): TimeEntrySaveResult

    suspend fun update(
        id: UUID,
        activityId: UUID,
        start: Instant,
        end: Instant
    ): TimeEntrySaveResult

    suspend fun delete(id: UUID)
}
