package com.faustino.ritmocontrol.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faustino.ritmocontrol.domain.HistoryCalculator
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import com.faustino.ritmocontrol.domain.TimeEntrySaveResult
import com.faustino.ritmocontrol.domain.TimeEntryValidationError
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val timeEntryRepository: TimeEntryRepository,
    trackedActivityRepository: TrackedActivityRepository,
    private val clock: Clock,
    private val zoneId: ZoneId
) : ViewModel() {

    private val activities = trackedActivityRepository.observeAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val editor = MutableStateFlow<HistoryEditorState?>(null)
    private val pendingDelete = MutableStateFlow<HistoryEntryUi?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        timeEntryRepository.observeCompleted(),
        activities,
        editor,
        pendingDelete
    ) { entries, activityList, editorState, deleteState ->
        val activitiesById = activityList.associateBy { it.id }
        HistoryUiState(
            days = HistoryCalculator.groupByDay(entries, zoneId).map { day ->
                HistoryDayUi(
                    date = day.date,
                    totalSeconds = day.total.seconds.coerceAtLeast(0),
                    entries = day.segments.map { segment ->
                        val activity = activitiesById[segment.entry.activityId]
                        HistoryEntryUi(
                            id = segment.entry.id,
                            activityName = activity?.name.orEmpty(),
                            activityColor = activity?.color ?: 0L,
                            startTime = segment.start.atZone(zoneId).toLocalTime(),
                            endTime = segment.end.atZone(zoneId).toLocalTime(),
                            durationSeconds = segment.duration.seconds.coerceAtLeast(0)
                        )
                    }
                )
            },
            isLoading = false,
            canAdd = activityList.any { !it.isArchived },
            editor = editorState,
            pendingDelete = deleteState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun onEvent(event: HistoryEvent) {
        when (event) {
            HistoryEvent.AddClicked -> openNewEditor()
            is HistoryEvent.EditClicked -> openEditor(event.entryId)
            HistoryEvent.DismissEditor -> editor.value = null
            is HistoryEvent.ActivitySelected -> updateEditor {
                it.copy(selectedActivityId = event.activityId, error = null)
            }
            is HistoryEvent.StartDateChanged -> updateEditor {
                it.copy(startDate = event.date, error = null)
            }
            is HistoryEvent.StartTimeChanged -> updateEditor {
                it.copy(startTime = event.time, error = null)
            }
            is HistoryEvent.EndDateChanged -> updateEditor {
                it.copy(endDate = event.date, error = null)
            }
            is HistoryEvent.EndTimeChanged -> updateEditor {
                it.copy(endTime = event.time, error = null)
            }
            HistoryEvent.SaveClicked -> save()
            is HistoryEvent.DeleteClicked -> pendingDelete.value = event.entry
            HistoryEvent.DismissDelete -> pendingDelete.value = null
            HistoryEvent.ConfirmDelete -> confirmDelete()
        }
    }

    private fun openNewEditor() {
        val available = activities.value.filterNot { it.isArchived }
        if (available.isEmpty()) return

        val end = clock.instant().atZone(zoneId)
            .withSecond(0)
            .withNano(0)
        val start = end.minusHours(1)

        editor.value = HistoryEditorState(
            activities = available,
            selectedActivityId = available.first().id,
            startDate = start.toLocalDate(),
            startTime = start.toLocalTime(),
            endDate = end.toLocalDate(),
            endTime = end.toLocalTime()
        )
    }

    private fun openEditor(entryId: UUID) {
        viewModelScope.launch {
            val entry = timeEntryRepository.getById(entryId) ?: return@launch
            val end = entry.endTime ?: return@launch
            val available = activities.value.filter { activity ->
                !activity.isArchived || activity.id == entry.activityId
            }
            val startLocal = entry.startTime.atZone(zoneId)
            val endLocal = end.atZone(zoneId)

            editor.value = HistoryEditorState(
                entryId = entry.id,
                activities = available,
                selectedActivityId = entry.activityId,
                startDate = startLocal.toLocalDate(),
                startTime = startLocal.toLocalTime().withSecond(0).withNano(0),
                endDate = endLocal.toLocalDate(),
                endTime = endLocal.toLocalTime().withSecond(0).withNano(0)
            )
        }
    }

    private fun save() {
        val current = editor.value ?: return
        val activityId = current.selectedActivityId
        if (activityId == null) {
            editor.value = current.copy(error = HistoryEditorError.ACTIVITY_REQUIRED)
            return
        }

        val start = current.startDate
            .atTime(current.startTime)
            .atZone(zoneId)
            .toInstant()
        val end = current.endDate
            .atTime(current.endTime)
            .atZone(zoneId)
            .toInstant()

        if (!end.isAfter(start)) {
            editor.value = current.copy(error = HistoryEditorError.INVALID_RANGE)
            return
        }

        editor.value = current.copy(error = null, isSaving = true)
        viewModelScope.launch {
            val result = if (current.entryId == null) {
                timeEntryRepository.create(activityId, start, end)
            } else {
                timeEntryRepository.update(current.entryId, activityId, start, end)
            }

            when (result) {
                is TimeEntrySaveResult.Success -> editor.value = null
                is TimeEntrySaveResult.Failure -> editor.update { state ->
                    state?.copy(
                        error = result.error.toEditorError(),
                        isSaving = false
                    )
                }
            }
        }
    }

    private fun confirmDelete() {
        val entry = pendingDelete.value ?: return
        pendingDelete.value = null
        viewModelScope.launch {
            timeEntryRepository.delete(entry.id)
        }
    }

    private fun updateEditor(
        transform: (HistoryEditorState) -> HistoryEditorState
    ) {
        editor.update { current -> current?.let(transform) }
    }

    private fun TimeEntryValidationError.toEditorError(): HistoryEditorError =
        when (this) {
            TimeEntryValidationError.INVALID_RANGE -> HistoryEditorError.INVALID_RANGE
            TimeEntryValidationError.OVERLAP -> HistoryEditorError.OVERLAP
        }
}
