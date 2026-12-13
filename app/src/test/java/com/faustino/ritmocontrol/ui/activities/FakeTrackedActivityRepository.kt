package com.faustino.ritmocontrol.ui.activities

import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeTrackedActivityRepository : TrackedActivityRepository {

    private val activities = MutableStateFlow<List<TrackedActivity>>(emptyList())

    val created = mutableListOf<TrackedActivity>()
    val updated = mutableListOf<TrackedActivity>()
    val archivedChanges = mutableListOf<Pair<UUID, Boolean>>()

    fun setActivities(value: List<TrackedActivity>) {
        activities.value = value
    }

    override fun observeActive(): Flow<List<TrackedActivity>> =
        activities.map { list ->
            list.filterNot { it.isArchived }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        }

    override fun observeAll(): Flow<List<TrackedActivity>> =
        activities.map { list ->
            list.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        }

    override suspend fun getById(id: UUID): TrackedActivity? =
        activities.value.firstOrNull { it.id == id }

    override suspend fun create(
        name: String,
        color: Long,
        categoryId: UUID?
    ): TrackedActivity {
        val activity = TrackedActivity(
            id = UUID.randomUUID(),
            name = name,
            color = color,
            categoryId = categoryId
        )
        created += activity
        activities.value = activities.value + activity
        return activity
    }

    override suspend fun update(activity: TrackedActivity) {
        updated += activity
        activities.value = activities.value.map {
            if (it.id == activity.id) activity else it
        }
    }

    override suspend fun setArchived(id: UUID, isArchived: Boolean) {
        archivedChanges += id to isArchived
        activities.value = activities.value.map {
            if (it.id == id) it.copy(isArchived = isArchived) else it
        }
    }
}
