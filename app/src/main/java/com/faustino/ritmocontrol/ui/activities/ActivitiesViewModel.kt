package com.faustino.ritmocontrol.ui.activities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faustino.ritmocontrol.domain.ActivityNameValidator
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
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
class ActivitiesViewModel @Inject constructor(
    private val repository: TrackedActivityRepository
) : ViewModel() {

    private val showArchived = MutableStateFlow(false)
    private val editor = MutableStateFlow<ActivityEditorState?>(null)

    private val activities: Flow<List<TrackedActivity>> = showArchived
        .flatMapLatest { archived ->
            if (archived) repository.observeAll() else repository.observeActive()
        }

    val uiState: StateFlow<ActivitiesUiState> = combine(
        activities,
        showArchived,
        editor
    ) { list, archived, editorState ->
        ActivitiesUiState(
            activities = list,
            isLoading = false,
            showArchived = archived,
            editor = editorState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ActivitiesUiState()
    )

    fun onEvent(event: ActivitiesEvent) {
        when (event) {
            is ActivitiesEvent.ShowArchivedChanged -> showArchived.value = event.showArchived
            ActivitiesEvent.AddClicked -> editor.value = ActivityEditorState()
            is ActivitiesEvent.EditClicked -> editor.value = ActivityEditorState(
                activity = event.activity,
                name = event.activity.name,
                color = event.activity.color
            )
            ActivitiesEvent.DismissEditor -> editor.value = null
            is ActivitiesEvent.NameChanged -> editor.update {
                it?.copy(name = event.name, nameError = false)
            }
            is ActivitiesEvent.ColorChanged -> editor.update {
                it?.copy(color = event.color)
            }
            ActivitiesEvent.SaveClicked -> save()
            is ActivitiesEvent.ToggleArchived -> toggleArchived(event.activity)
        }
    }

    private fun save() {
        val current = editor.value ?: return
        val name = ActivityNameValidator.normalize(current.name)
        if (name == null) {
            editor.value = current.copy(nameError = true)
            return
        }
        viewModelScope.launch {
            val original = current.activity
            if (original == null) {
                repository.create(name = name, color = current.color)
            } else {
                repository.update(original.copy(name = name, color = current.color))
            }
            editor.value = null
        }
    }

    private fun toggleArchived(activity: TrackedActivity) {
        viewModelScope.launch {
            repository.setArchived(id = activity.id, isArchived = !activity.isArchived)
        }
    }
}
