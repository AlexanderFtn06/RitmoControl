package com.faustino.ritmocontrol.ui.timer

import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import com.faustino.ritmocontrol.domain.TimeEntrySaveResult
import com.faustino.ritmocontrol.domain.TimeEntryValidationError
import com.faustino.ritmocontrol.domain.TimeEntryValidator
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeTimeEntryRepository : TimeEntryRepository {

    private val entries = MutableStateFlow<List<TimeEntry>>(emptyList())

    val overlapRequests = mutableListOf<Pair<Instant, Instant>>()
    var completedRequests = 0
        private set

    fun activeEntry(): TimeEntry? = entries.value.firstOrNull { it.endTime == null }

    fun entriesFor(activityId: UUID): List<TimeEntry> =
        entries.value.filter { it.activityId == activityId }

    fun allEntries(): List<TimeEntry> = entries.value

    fun setEntries(value: List<TimeEntry>) {
        entries.value = value
    }

    override fun observeActive(): Flow<TimeEntry?> =
        entries.map { list -> list.firstOrNull { it.endTime == null } }

    override fun observeCompleted(): Flow<List<TimeEntry>> {
        completedRequests++
        return entries.map { list ->
            list.filter { it.endTime != null }.sortedByDescending { it.startTime }
        }
    }

    override fun observeOverlapping(start: Instant, end: Instant): Flow<List<TimeEntry>> {
        overlapRequests += start to end
        return entries.map { list ->
            list.filter { entry ->
                entry.startTime < end && (entry.endTime == null || entry.endTime > start)
            }
        }
    }

    override suspend fun getById(id: UUID): TimeEntry? =
        entries.value.firstOrNull { it.id == id }

    override suspend fun start(activityId: UUID, at: Instant): TimeEntry {
        val start = at.toWholeSeconds()
        val active = activeEntry()
        if (active?.activityId == activityId) return active

        val closed = entries.value.map { entry ->
            if (entry.endTime == null) {
                entry.copy(endTime = maxOf(start, entry.startTime))
            } else {
                entry
            }
        }
        val newEntry = TimeEntry(
            id = UUID.randomUUID(),
            activityId = activityId,
            startTime = start,
            endTime = null
        )
        entries.value = closed + newEntry
        return newEntry
    }

    override suspend fun stop(at: Instant): TimeEntry? {
        val end = at.toWholeSeconds()
        val active = activeEntry() ?: return null
        val stopped = active.copy(endTime = maxOf(end, active.startTime))
        entries.value = entries.value.map { entry ->
            if (entry.id == active.id) stopped else entry
        }
        return stopped
    }

    override suspend fun create(
        activityId: UUID,
        start: Instant,
        end: Instant
    ): TimeEntrySaveResult {
        val startAt = start.toWholeSeconds()
        val endAt = end.toWholeSeconds()
        val error = TimeEntryValidator.validate(startAt, endAt, entries.value)
        if (error != null) return TimeEntrySaveResult.Failure(error)

        val entry = TimeEntry(
            id = UUID.randomUUID(),
            activityId = activityId,
            startTime = startAt,
            endTime = endAt
        )
        entries.value = entries.value + entry
        return TimeEntrySaveResult.Success(entry)
    }

    override suspend fun update(
        id: UUID,
        activityId: UUID,
        start: Instant,
        end: Instant
    ): TimeEntrySaveResult {
        val startAt = start.toWholeSeconds()
        val endAt = end.toWholeSeconds()
        val error = TimeEntryValidator.validate(
            start = startAt,
            end = endAt,
            entries = entries.value,
            excludeId = id
        )
        if (error != null) return TimeEntrySaveResult.Failure(error)

        val index = entries.value.indexOfFirst { it.id == id }
        if (index == -1) {
            return TimeEntrySaveResult.Failure(TimeEntryValidationError.INVALID_RANGE)
        }

        val entry = TimeEntry(
            id = id,
            activityId = activityId,
            startTime = startAt,
            endTime = endAt
        )
        entries.value = entries.value.toMutableList().also { it[index] = entry }
        return TimeEntrySaveResult.Success(entry)
    }

    override suspend fun delete(id: UUID) {
        entries.value = entries.value.filterNot { it.id == id }
    }

    private fun Instant.toWholeSeconds(): Instant =
        truncatedTo(ChronoUnit.SECONDS)
}
