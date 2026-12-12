package com.faustino.ritmocontrol.data.repository

import androidx.room.withTransaction
import com.faustino.ritmocontrol.data.local.RitmoControlDatabase
import com.faustino.ritmocontrol.data.local.TimeEntryDao
import com.faustino.ritmocontrol.data.local.toDomain
import com.faustino.ritmocontrol.data.local.toEntity
import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import java.time.Instant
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

    override fun observeOverlapping(start: Instant, end: Instant): Flow<List<TimeEntry>> =
        dao.observeOverlapping(start, end).map { entries ->
            entries.map { it.toDomain() }
        }

    override suspend fun start(activityId: UUID, at: Instant): TimeEntry =
        database.withTransaction {
            val active = dao.getActive()
            if (active?.activityId == activityId) {
                active.toDomain()
            } else {
                dao.finishActive(at)
                val entry = TimeEntry(
                    id = UUID.randomUUID(),
                    activityId = activityId,
                    startTime = at,
                    endTime = null
                )
                dao.insert(entry.toEntity())
                entry
            }
        }

    override suspend fun stop(at: Instant): TimeEntry? =
        database.withTransaction {
            val active = dao.getActive() ?: return@withTransaction null
            dao.finishActive(at)
            active.copy(endTime = maxOf(at, active.startTime)).toDomain()
        }
}
