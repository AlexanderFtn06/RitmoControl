package com.faustino.ritmocontrol.ui.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TimerViewModel @Inject constructor(
    private val timeEntryRepository: TimeEntryRepository,
    private val trackedActivityRepository: TrackedActivityRepository,
    private val clock: Clock
) : ViewModel() {

    /**
     * Emite la entrada activa junto con el instante actual.
     * Solo tickea cuando hay una entrada activa; el tiempo transcurrido
     * siempre se recalcula desde startTime, nunca se acumula.
     */
    private val session: Flow<TimerSession> = timeEntryRepository.observeActive()
        .flatMapLatest { entry ->
            if (entry == null) {
                flowOf(TimerSession(entry = null, now = clock.instant()))
            } else {
                flow {
                    while (true) {
                        emit(TimerSession(entry = entry, now = clock.instant()))
                        delay(TICK_INTERVAL_MILLIS)
                    }
                }
            }
        }

    val uiState: StateFlow<TimerUiState> = combine(
        trackedActivityRepository.observeAll(),
        session
    ) { activities, currentSession ->
        val activeEntry = currentSession.entry
        TimerUiState(
            activities = activities
                .filter { activity ->
                    !activity.isArchived || activity.id == activeEntry?.activityId
                }
                .map { activity ->
                    val active = activeEntry?.takeIf { it.activityId == activity.id }
                    TimerActivityItem(
                        id = activity.id,
                        name = activity.name,
                        color = activity.color,
                        isActive = active != null,
                        elapsedSeconds = active?.let {
                            elapsedSeconds(it.startTime, currentSession.now)
                        } ?: 0L
                    )
                },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TimerUiState()
    )

    fun onEvent(event: TimerEvent) {
        when (event) {
            is TimerEvent.StartClicked -> viewModelScope.launch {
                timeEntryRepository.start(event.activityId, clock.instant())
            }
            TimerEvent.StopClicked -> viewModelScope.launch {
                timeEntryRepository.stop(clock.instant())
            }
        }
    }

    private fun elapsedSeconds(startTime: Instant, now: Instant): Long =
        Duration.between(startTime, now).seconds.coerceAtLeast(0)

    private data class TimerSession(
        val entry: TimeEntry?,
        val now: Instant
    )

    private companion object {
        const val TICK_INTERVAL_MILLIS = 1_000L
    }
}
