package com.faustino.ritmocontrol.data.repository

import com.faustino.ritmocontrol.data.local.TrackedActivityDao
import com.faustino.ritmocontrol.data.local.TrackedActivityEntity
import com.faustino.ritmocontrol.data.local.toDomain
import com.faustino.ritmocontrol.data.local.toEntity
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TrackedActivityRepositoryImpl @Inject constructor(
    private val dao: TrackedActivityDao
) : TrackedActivityRepository {

    override fun observeActive(): Flow<List<TrackedActivity>> =
        dao.observeActive().map { entities -> entities.map { it.toDomain() } }

    override fun observeAll(): Flow<List<TrackedActivity>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: UUID): TrackedActivity? =
        dao.getById(id)?.toDomain()

    override suspend fun create(
        name: String,
        color: Long,
        categoryId: UUID?
    ): TrackedActivity {
        val entity = TrackedActivityEntity(
            id = UUID.randomUUID(),
            name = name,
            color = color,
            categoryId = categoryId
        )
        dao.insert(entity)
        return entity.toDomain()
    }

    override suspend fun update(activity: TrackedActivity) {
        dao.update(activity.toEntity())
    }

    override suspend fun setArchived(id: UUID, isArchived: Boolean) {
        dao.setArchived(id, isArchived)
    }
}
