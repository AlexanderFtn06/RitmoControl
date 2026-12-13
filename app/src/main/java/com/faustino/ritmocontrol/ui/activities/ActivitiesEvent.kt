package com.faustino.ritmocontrol.ui.activities

import com.faustino.ritmocontrol.domain.TrackedActivity
import java.util.UUID

sealed interface ActivitiesEvent {

    data class ShowArchivedChanged(val showArchived: Boolean) : ActivitiesEvent

    data object AddClicked : ActivitiesEvent

    data class EditClicked(val activity: TrackedActivity) : ActivitiesEvent

    data object DismissEditor : ActivitiesEvent

    data class NameChanged(val name: String) : ActivitiesEvent

    data class ColorChanged(val color: Long) : ActivitiesEvent

    data class CategorySelected(val categoryId: UUID?) : ActivitiesEvent

    data object SaveClicked : ActivitiesEvent

    data class ToggleArchived(val activity: TrackedActivity) : ActivitiesEvent
}
