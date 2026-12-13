package com.faustino.ritmocontrol.ui.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faustino.ritmocontrol.domain.DailyTotals
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TimerViewModel @Inject constructor(
    private val timeEntryRepository: TimeEntryRepository,
    private val trackedActivityRepository: TrackedActivityRepository,
    private val clock: Clock,
    private val zoneId: ZoneId
) : ViewModel() {

    /**
     * Emite el instante actual cada segundo mientras la pantalla está visible.
     * El tiempo transcurrido y el total de hoy se recalculan siempre desde
     * los registros y el reloj, nunca se acumulan.
     */
    private val ticker: Flow<Instant> = flow {
        while (true) {
            emit(clock.instant())
            delay(TICK_INTERVAL_MILLIS)
        }
    }

    val uiState: StateFlow<TimerUiState> = combine(
        trackedActivityRepository.observeAll(),
        timeEntryRepository.observeActive(),
        timeEntryRepository.observeCompleted(),
        ticker
    ) { activities, activeEntry, completedEntries, now ->
        val today = now.atZone(zoneId).toLocalDate()
        val entriesForTotals = if (activeEntry == null) {
            completedEntries
        } else {
            completedEntries + activeEntry
        }
        val todayTotals = DailyTotals.totalsForDate(
            entries = entriesForTotals,
            date = today,
            zone = zoneId,
            now = now
        )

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
                            elapsedSeconds(it.startTime, now)
                        } ?: 0L,
                        todaySeconds = todayTotals[activity.id]
                            ?.seconds
                            ?.coerceAtLeast(0)
                            ?: 0L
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

    private companion object {
        const val TICK_INTERVAL_MILLIS = 1_000L
    }
}
