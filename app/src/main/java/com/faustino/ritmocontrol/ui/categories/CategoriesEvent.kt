package com.faustino.ritmocontrol.ui.categories

import com.faustino.ritmocontrol.domain.Category

sealed interface CategoriesEvent {

    data class ShowArchivedChanged(val showArchived: Boolean) : CategoriesEvent

    data object AddClicked : CategoriesEvent

    data class EditClicked(val category: Category) : CategoriesEvent

    data object DismissEditor : CategoriesEvent

    data class NameChanged(val name: String) : CategoriesEvent

    data class ColorChanged(val color: Long) : CategoriesEvent

    data object SaveClicked : CategoriesEvent

    data class ToggleArchived(val category: Category) : CategoriesEvent
}
