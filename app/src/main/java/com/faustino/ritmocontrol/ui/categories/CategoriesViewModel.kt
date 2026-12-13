package com.faustino.ritmocontrol.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.domain.CategoryRepository
import com.faustino.ritmocontrol.domain.NameValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val repository: CategoryRepository
) : ViewModel() {

    private val showArchived = MutableStateFlow(false)
    private val editor = MutableStateFlow<CategoryEditorState?>(null)

    private val categories: Flow<List<Category>> = showArchived
        .flatMapLatest { archived ->
            if (archived) repository.observeAll() else repository.observeActive()
        }

    val uiState: StateFlow<CategoriesUiState> = combine(
        categories,
        showArchived,
        editor
    ) { list, archived, editorState ->
        CategoriesUiState(
            categories = list,
            isLoading = false,
            showArchived = archived,
            editor = editorState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoriesUiState()
    )

    fun onEvent(event: CategoriesEvent) {
        when (event) {
            is CategoriesEvent.ShowArchivedChanged -> showArchived.value = event.showArchived
            CategoriesEvent.AddClicked -> editor.value = CategoryEditorState()
            is CategoriesEvent.EditClicked -> editor.value = CategoryEditorState(
                category = event.category,
                name = event.category.name,
                color = event.category.color
            )
            CategoriesEvent.DismissEditor -> editor.value = null
            is CategoriesEvent.NameChanged -> editor.update {
                it?.copy(name = event.name, nameError = false)
            }
            is CategoriesEvent.ColorChanged -> editor.update {
                it?.copy(color = event.color)
            }
            CategoriesEvent.SaveClicked -> save()
            is CategoriesEvent.ToggleArchived -> toggleArchived(event.category)
        }
    }

    private fun save() {
        val current = editor.value ?: return
        val name = NameValidator.normalize(current.name)
        if (name == null) {
            editor.value = current.copy(nameError = true)
            return
        }
        viewModelScope.launch {
            val original = current.category
            if (original == null) {
                repository.create(name = name, color = current.color)
            } else {
                repository.update(original.copy(name = name, color = current.color))
            }
            editor.value = null
        }
    }

    private fun toggleArchived(category: Category) {
        viewModelScope.launch {
            repository.setArchived(
                id = category.id,
                isArchived = !category.isArchived
            )
        }
    }
}
