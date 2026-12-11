package com.faustino.ritmocontrol.timer.domain

import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.Flow

interface TimeEntryRepository {

    fun observeActive(): Flow<TimeEntry?>

    fun observeOverlapping(start: Instant, end: Instant): Flow<List<TimeEntry>>

    suspend fun start(activityId: UUID, at: Instant): TimeEntry

    suspend fun stop(at: Instant): TimeEntry?
}
