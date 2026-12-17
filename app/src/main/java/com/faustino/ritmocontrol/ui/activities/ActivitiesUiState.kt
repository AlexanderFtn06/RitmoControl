package com.faustino.ritmocontrol.ui.activities

import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.common.DEFAULT_COLOR
import java.util.UUID

/** Primer color de la paleta; se usa al crear una actividad. */
const val DEFAULT_ACTIVITY_COLOR: Long = DEFAULT_COLOR

data class ActivitiesUiState(
    val activities: List<TrackedActivity> = emptyList(),
    val isLoading: Boolean = true,
    val showArchived: Boolean = false,
    val editor: ActivityEditorState? = null,
    val categories: List<Category> = emptyList()
) {
    val isEmpty: Boolean get() = !isLoading && activities.isEmpty()
}

data class ActivityEditorState(
    val activity: TrackedActivity? = null,
    val name: String = "",
    val color: Long = DEFAULT_ACTIVITY_COLOR,
    val categoryId: UUID? = null,
    val categoryOptions: List<Category> = emptyList(),
    val nameError: Boolean = false
) {
    val isEditing: Boolean get() = activity != null
}
