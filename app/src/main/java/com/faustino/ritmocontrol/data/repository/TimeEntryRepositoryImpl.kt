package com.faustino.ritmocontrol.data.repository

import androidx.room.withTransaction
import com.faustino.ritmocontrol.data.local.RitmoControlDatabase
import com.faustino.ritmocontrol.data.local.TimeEntryDao
import com.faustino.ritmocontrol.data.local.toDomain
import com.faustino.ritmocontrol.data.local.toEntity
import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import com.faustino.ritmocontrol.domain.TimeEntrySaveResult
import com.faustino.ritmocontrol.domain.TimeEntryValidationError
import com.faustino.ritmocontrol.domain.TimeEntryValidator
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TimeEntryRepositoryImpl @Inject constructor(
    private val database: RitmoControlDatabase,
    private val dao: TimeEntryDao
) : TimeEntryRepository {

    override fun observeActive(): Flow<TimeEntry?> =
        dao.observeActive().map { entry -> entry?.toDomain() }

    override fun observeCompleted(): Flow<List<TimeEntry>> =
        dao.observeCompleted().map { entries -> entries.map { it.toDomain() } }

    override fun observeOverlapping(start: Instant, end: Instant): Flow<List<TimeEntry>> =
        dao.observeOverlapping(start, end).map { entries ->
            entries.map { it.toDomain() }
        }

    override suspend fun getById(id: UUID): TimeEntry? =
        dao.getById(id)?.toDomain()

    override suspend fun start(activityId: UUID, at: Instant): TimeEntry =
        database.withTransaction {
            val start = at.toWholeSeconds()
            val active = dao.getActive()
            if (active?.activityId == activityId) {
                active.toDomain()
            } else {
                dao.finishActive(start)
                val entry = TimeEntry(
                    id = UUID.randomUUID(),
                    activityId = activityId,
                    startTime = start,
                    endTime = null
                )
                dao.insert(entry.toEntity())
                entry
            }
        }

    override suspend fun stop(at: Instant): TimeEntry? =
        database.withTransaction {
            val end = at.toWholeSeconds()
            val active = dao.getActive() ?: return@withTransaction null
            dao.finishActive(end)
            active.copy(endTime = maxOf(end, active.startTime)).toDomain()
        }

    override suspend fun create(
        activityId: UUID,
        start: Instant,
        end: Instant
    ): TimeEntrySaveResult =
        database.withTransaction {
            val startAt = start.toWholeSeconds()
            val endAt = end.toWholeSeconds()
            if (!endAt.isAfter(startAt)) {
                return@withTransaction TimeEntrySaveResult.Failure(
                    TimeEntryValidationError.INVALID_RANGE
                )
            }

            val overlapping = dao.getOverlapping(startAt, endAt).map { it.toDomain() }
            val error = TimeEntryValidator.validate(startAt, endAt, overlapping)
            if (error != null) {
                return@withTransaction TimeEntrySaveResult.Failure(error)
            }

            val entry = TimeEntry(
                id = UUID.randomUUID(),
                activityId = activityId,
                startTime = startAt,
                endTime = endAt
            )
            dao.insert(entry.toEntity())
            TimeEntrySaveResult.Success(entry)
        }

    override suspend fun update(
        id: UUID,
        activityId: UUID,
        start: Instant,
        end: Instant
    ): TimeEntrySaveResult =
        database.withTransaction {
            val startAt = start.toWholeSeconds()
            val endAt = end.toWholeSeconds()
            if (!endAt.isAfter(startAt)) {
                return@withTransaction TimeEntrySaveResult.Failure(
                    TimeEntryValidationError.INVALID_RANGE
                )
            }

            val overlapping = dao.getOverlapping(startAt, endAt).map { it.toDomain() }
            val error = TimeEntryValidator.validate(
                start = startAt,
                end = endAt,
                entries = overlapping,
                excludeId = id
            )
            if (error != null) {
                return@withTransaction TimeEntrySaveResult.Failure(error)
            }

            val entry = TimeEntry(
                id = id,
                activityId = activityId,
                startTime = startAt,
                endTime = endAt
            )
            dao.update(entry.toEntity())
            TimeEntrySaveResult.Success(entry)
        }

    override suspend fun delete(id: UUID) {
        dao.deleteById(id)
    }

    private fun Instant.toWholeSeconds(): Instant =
        truncatedTo(ChronoUnit.SECONDS)
}
