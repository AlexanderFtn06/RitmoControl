package com.faustino.ritmocontrol.activities.domain

import java.util.UUID
import kotlinx.coroutines.flow.Flow

interface TrackedActivityRepository {

    fun observeActive(): Flow<List<TrackedActivity>>

    fun observeAll(): Flow<List<TrackedActivity>>

    suspend fun getById(id: UUID): TrackedActivity?

    suspend fun create(name: String, color: Long): TrackedActivity

    suspend fun update(activity: TrackedActivity)

    suspend fun setArchived(id: UUID, isArchived: Boolean)
}
