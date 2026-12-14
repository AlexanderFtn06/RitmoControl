package com.faustino.ritmocontrol.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faustino.ritmocontrol.domain.CategoryRepository
import com.faustino.ritmocontrol.domain.TimeEntryRepository
import com.faustino.ritmocontrol.domain.TrackedActivityRepository
import com.faustino.ritmocontrol.domain.WeeklySummaryCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val timeEntryRepository: TimeEntryRepository,
    trackedActivityRepository: TrackedActivityRepository,
    private val categoryRepository: CategoryRepository,
    private val clock: Clock,
    private val zoneId: ZoneId
) : ViewModel() {

    private val initialWeekStart = currentWeekStart()
    private val selectedWeekStart = MutableStateFlow(initialWeekStart)
    private val viewMode = MutableStateFlow(SummaryViewMode.BY_ACTIVITY)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SummaryUiState> = combine(
        selectedWeekStart,
        timeEntryRepository.observeActive()
    ) { weekStart, activeEntry ->
        weekStart to activeEntry
    }.flatMapLatest { (weekStart, activeEntry) ->
        val range = WeeklySummaryCalculator.weekRange(weekStart, zoneId)
        val needsTicker = weekStart == currentWeekStart() && activeEntry != null
        val nowFlow = if (needsTicker) {
            tickerFor(weekStart)
        } else {
            flowOf(clock.instant())
        }

        combine(
            timeEntryRepository.observeOverlapping(range.start, range.end),
            trackedActivityRepository.observeAll(),
            categoryRepository.observeAll(),
            nowFlow,
            viewMode
        ) { entries, activities, categories, now, mode ->
            val summary = WeeklySummaryCalculator.summarize(
                entries = entries,
                activities = activities,
                weekStart = weekStart,
                zone = zoneId,
                now = now
            )
            val currentWeekStart = currentWeekStart(now)
            val categoriesById = categories.associateBy { it.id }
            val categoryRows = WeeklySummaryCalculator
                .groupByCategory(summary, categoriesById)
                .map { categoryTotal ->
                    SummaryCategoryUi(
                        categoryId = categoryTotal.category?.id,
                        name = categoryTotal.category?.name,
                        color = categoryTotal.category?.color,
                        totalSeconds = categoryTotal.totalSeconds.coerceAtLeast(0),
                        entryCount = categoryTotal.entryCount,
                        percentage = categoryTotal.percentage,
                        isArchived = categoryTotal.category?.isArchived ?: false
                    )
                }

            SummaryUiState(
                weekStart = summary.weekStart,
                weekEnd = summary.weekEnd,
                totalSeconds = summary.total.seconds.coerceAtLeast(0),
                activities = summary.activities.map { item ->
                    SummaryActivityUi(
                        activityId = item.activity.id,
                        name = item.activity.name,
                        color = item.activity.color,
                        totalSeconds = item.total.seconds.coerceAtLeast(0),
                        entryCount = item.entryCount,
                        percentage = item.percentage,
                        isArchived = item.activity.isArchived
                    )
                },
                categoryRows = categoryRows,
                viewMode = mode,
                canGoNext = weekStart.isBefore(currentWeekStart),
                isCurrentWeek = weekStart == currentWeekStart,
                isLoading = false
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SummaryUiState(
            weekStart = initialWeekStart,
            weekEnd = initialWeekStart.plusDays(6),
            isLoading = true
        )
    )

    fun onEvent(event: SummaryEvent) {
        when (event) {
            SummaryEvent.PreviousWeek -> selectedWeekStart.update { weekStart ->
                weekStart.minusWeeks(1)
            }

            SummaryEvent.NextWeek -> {
                val currentWeekStart = currentWeekStart()
                selectedWeekStart.update { weekStart ->
                    if (weekStart.isBefore(currentWeekStart)) {
                        weekStart.plusWeeks(1)
                    } else {
                        weekStart
                    }
                }
            }

            SummaryEvent.CurrentWeek -> {
                selectedWeekStart.value = currentWeekStart()
            }

            is SummaryEvent.ViewModeChanged -> {
                viewMode.value = event.mode
            }
        }
    }

    /**
     * Solo emite periódicamente mientras la semana seleccionada sigue siendo
     * la actual. Al cambiar de semana deja de emitir para no mantener un
     * ticker activo en semanas pasadas.
     */
    private fun tickerFor(weekStart: LocalDate): Flow<Instant> = flow {
        while (true) {
            val now = clock.instant()
            emit(now)
            if (currentWeekStart(now) != weekStart) return@flow
            delay(TICK_INTERVAL_MILLIS)
        }
    }

    private fun currentWeekStart(now: Instant = clock.instant()): LocalDate =
        WeeklySummaryCalculator.weekStartFor(now.atZone(zoneId).toLocalDate())

    private companion object {
        const val TICK_INTERVAL_MILLIS = 1_000L
    }
}
