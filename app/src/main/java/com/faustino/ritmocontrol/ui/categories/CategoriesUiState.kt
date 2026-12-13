package com.faustino.ritmocontrol.ui.categories

import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.ui.common.DEFAULT_COLOR

/** Primer color de la paleta; se usa al crear una categoría. */
const val DEFAULT_CATEGORY_COLOR: Long = DEFAULT_COLOR

data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val showArchived: Boolean = false,
    val editor: CategoryEditorState? = null
) {
    val isEmpty: Boolean get() = !isLoading && categories.isEmpty()
}

data class CategoryEditorState(
    val category: Category? = null,
    val name: String = "",
    val color: Long = DEFAULT_CATEGORY_COLOR,
    val nameError: Boolean = false
) {
    val isEditing: Boolean get() = category != null
}
