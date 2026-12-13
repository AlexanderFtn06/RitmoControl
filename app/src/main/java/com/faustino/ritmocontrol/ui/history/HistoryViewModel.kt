package com.faustino.ritmocontrol.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faustino.ritmocontrol.domain.HistoryCalculator
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HistoryViewModel @Inject constructor(
    timeEntryRepository: TimeEntryRepository,
    trackedActivityRepository: TrackedActivityRepository,
    private val zoneId: ZoneId
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = combine(
        timeEntryRepository.observeCompleted(),
        trackedActivityRepository.observeAll()
    ) { entries, activities ->
        val activitiesById = activities.associateBy { it.id }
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
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )
}
