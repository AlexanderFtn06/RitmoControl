package com.faustino.ritmocontrol.ui.activities

import com.faustino.ritmocontrol.domain.TrackedActivity

/** Primer color de la paleta; se usa al crear una actividad. */
const val DEFAULT_ACTIVITY_COLOR: Long = 0xFF6750A4L

data class ActivitiesUiState(
    val activities: List<TrackedActivity> = emptyList(),
    val isLoading: Boolean = true,
    val showArchived: Boolean = false,
    val editor: ActivityEditorState? = null
) {
    val isEmpty: Boolean get() = !isLoading && activities.isEmpty()
}

data class ActivityEditorState(
    val activity: TrackedActivity? = null,
    val name: String = "",
    val color: Long = DEFAULT_ACTIVITY_COLOR,
    val nameError: Boolean = false
) {
    val isEditing: Boolean get() = activity != null
}
