package com.faustino.ritmocontrol.ui.summary

import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.activities.FakeTrackedActivityRepository
import com.faustino.ritmocontrol.ui.timer.FakeClock
import com.faustino.ritmocontrol.ui.timer.FakeTimeEntryRepository
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SummaryViewModelTest {

    private val activityA = TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        name = "Correr",
        color = 0xFFE53935
    )

    private val activityB = TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
        name = "Leer",
        color = 0xFF43A047
    )

    private val activityC = TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000003"),
        name = "Estudiar",
        color = 0xFF1E88E5
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `el estado inicial esta cargando y empieza en la semana actual`() {
        val clock = FakeClock(Instant.parse("2026-01-08T12:00:00Z"))
        val viewModel = SummaryViewModel(
            FakeTimeEntryRepository(),
            FakeTrackedActivityRepository(),
            clock,
            ZoneOffset.UTC
        )

        val state = viewModel.uiState.value
        assertTrue(state.isLoading)
        assertEquals(LocalDate.of(2026, 1, 5), state.weekStart)
        assertEquals(LocalDate.of(2026, 1, 11), state.weekEnd)
        assertFalse(state.canGoNext)
        assertTrue(state.isCurrentWeek)
    }

    @Test
    fun `muestra total, actividades ordenadas y porcentajes`() = runTest {
        val clock = FakeClock(Instant.parse("2026-01-08T12:00:00Z"))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA, activityB, activityC))
        timeRepository.setEntries(
            listOf(
                entry(activityA, "2026-01-05T10:00:00Z", "2026-01-05T12:00:00Z"),
                entry(activityB, "2026-01-06T13:00:00Z", "2026-01-06T14:00:00Z"),
                entry(activityC, "2026-01-07T15:00:00Z", "2026-01-07T15:30:00Z")
            )
        )
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isEmpty)
        assertEquals(12_600L, state.totalSeconds)
        assertEquals(
            listOf(activityA.id, activityB.id, activityC.id),
            state.activities.map { it.activityId }
        )
        assertEquals(
            listOf(7_200L, 3_600L, 1_800L),
            state.activities.map { it.totalSeconds }
        )
        assertEquals(listOf(1, 1, 1), state.activities.map { it.entryCount })
        assertEquals(listOf(57, 29, 14), state.activities.map { it.percentage })
        assertEquals(LocalDate.of(2026, 1, 11), state.weekEnd)
        assertFalse(state.canGoNext)
    }

    @Test
    fun `incluye una actividad archivada`() = runTest {
        val clock = FakeClock(Instant.parse("2026-01-08T12:00:00Z"))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        val archived = activityA.copy(isArchived = true)
        activityRepository.setActivities(listOf(archived))
        timeRepository.setEntries(
            listOf(entry(archived, "2026-01-05T10:00:00Z", "2026-01-05T11:00:00Z"))
        )
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        val item = viewModel.uiState.value.activities.single()
        assertEquals(archived.id, item.activityId)
        assertEquals(archived.name, item.name)
        assertTrue(item.isArchived)
        assertEquals(3_600L, item.totalSeconds)
        assertEquals(100, item.percentage)
    }

    @Test
    fun `consulta solo el rango de la semana y no lee todo el historial`() = runTest {
        val clock = FakeClock(Instant.parse("2026-01-08T12:00:00Z"))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        assertEquals(0, timeRepository.completedRequests)
        assertEquals(
            Instant.parse("2026-01-05T00:00:00Z") to
                Instant.parse("2026-01-12T00:00:00Z"),
            timeRepository.overlapRequests.last()
        )

        viewModel.onEvent(SummaryEvent.PreviousWeek)
        runCurrent()

        assertEquals(0, timeRepository.completedRequests)
        assertEquals(
            Instant.parse("2025-12-29T00:00:00Z") to
                Instant.parse("2026-01-05T00:00:00Z"),
            timeRepository.overlapRequests.last()
        )
    }

    @Test
    fun `navega entre semanas y no permite avanzar al futuro`() = runTest {
        val clock = FakeClock(Instant.parse("2026-01-08T12:00:00Z"))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        assertEquals(LocalDate.of(2026, 1, 5), viewModel.uiState.value.weekStart)
        assertFalse(viewModel.uiState.value.canGoNext)
        assertTrue(viewModel.uiState.value.isCurrentWeek)

        viewModel.onEvent(SummaryEvent.NextWeek)
        runCurrent()

        assertEquals(LocalDate.of(2026, 1, 5), viewModel.uiState.value.weekStart)

        viewModel.onEvent(SummaryEvent.PreviousWeek)
        runCurrent()

        assertEquals(LocalDate.of(2025, 12, 29), viewModel.uiState.value.weekStart)
        assertEquals(LocalDate.of(2026, 1, 4), viewModel.uiState.value.weekEnd)
        assertTrue(viewModel.uiState.value.canGoNext)
        assertFalse(viewModel.uiState.value.isCurrentWeek)

        viewModel.onEvent(SummaryEvent.NextWeek)
        runCurrent()

        assertEquals(LocalDate.of(2026, 1, 5), viewModel.uiState.value.weekStart)
        assertFalse(viewModel.uiState.value.canGoNext)
        assertTrue(viewModel.uiState.value.isCurrentWeek)

        viewModel.onEvent(SummaryEvent.PreviousWeek)
        viewModel.onEvent(SummaryEvent.CurrentWeek)
        runCurrent()

        assertEquals(LocalDate.of(2026, 1, 5), viewModel.uiState.value.weekStart)
        assertFalse(viewModel.uiState.value.canGoNext)
        assertTrue(viewModel.uiState.value.isCurrentWeek)
    }

    @Test
    fun `la sesion activa actualiza el total cada segundo en la semana actual`() = runTest {
        val clock = CountingClock(FakeClock(Instant.parse("2026-01-12T00:00:30Z")))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA, "2026-01-12T00:00:00Z", null))
        )
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        assertEquals(30L, viewModel.uiState.value.totalSeconds)
        assertTrue(viewModel.uiState.value.isCurrentWeek)

        clock.reset()
        clock.advanceBy(Duration.ofSeconds(1))
        advanceTimeBy(1_000)
        runCurrent()

        assertEquals(31L, viewModel.uiState.value.totalSeconds)
        assertTrue(clock.instantCalls > 0)
    }

    @Test
    fun `no actualiza por tiempo en una semana pasada`() = runTest {
        val clock = CountingClock(FakeClock(Instant.parse("2026-01-12T00:00:30Z")))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA, "2026-01-11T23:00:00Z", null))
        )
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        viewModel.onEvent(SummaryEvent.PreviousWeek)
        runCurrent()

        assertEquals(LocalDate.of(2026, 1, 5), viewModel.uiState.value.weekStart)
        assertEquals(3_600L, viewModel.uiState.value.totalSeconds)
        assertFalse(viewModel.uiState.value.isCurrentWeek)

        clock.reset()
        clock.advanceBy(Duration.ofSeconds(2))
        advanceTimeBy(2_000)
        runCurrent()

        assertEquals(3_600L, viewModel.uiState.value.totalSeconds)
        assertEquals(0, clock.instantCalls)
    }

    @Test
    fun `no actualiza por tiempo si no hay sesion activa`() = runTest {
        val clock = CountingClock(FakeClock(Instant.parse("2026-01-08T12:00:00Z")))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA, "2026-01-05T10:00:00Z", "2026-01-05T11:00:00Z"))
        )
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        assertEquals(3_600L, viewModel.uiState.value.totalSeconds)

        clock.reset()
        clock.advanceBy(Duration.ofSeconds(2))
        advanceTimeBy(2_000)
        runCurrent()

        assertEquals(3_600L, viewModel.uiState.value.totalSeconds)
        assertEquals(0, clock.instantCalls)
    }

    @Test
    fun `una semana sin actividad esta vacia`() = runTest {
        val clock = FakeClock(Instant.parse("2026-01-08T12:00:00Z"))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isEmpty)
        assertEquals(0L, state.totalSeconds)
        assertTrue(state.activities.isEmpty())
    }

    private fun TestScope.createViewModel(
        timeRepository: FakeTimeEntryRepository,
        activityRepository: FakeTrackedActivityRepository,
        clock: Clock,
        zoneId: ZoneId = ZoneOffset.UTC
    ): SummaryViewModel {
        val viewModel = SummaryViewModel(
            timeRepository,
            activityRepository,
            clock,
            zoneId
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        return viewModel
    }

    private fun entry(
        activity: TrackedActivity,
        start: String,
        end: String?
    ): TimeEntry = TimeEntry(
        id = UUID.randomUUID(),
        activityId = activity.id,
        startTime = Instant.parse(start),
        endTime = end?.let(Instant::parse)
    )

    private class CountingClock(
        private val delegate: FakeClock
    ) : Clock() {

        var instantCalls = 0
            private set

        override fun getZone(): ZoneId = delegate.zone

        override fun withZone(zone: ZoneId): Clock = this

        override fun instant(): Instant {
            instantCalls++
            return delegate.instant()
        }

        fun advanceBy(duration: Duration) {
            delegate.advanceBy(duration)
        }

        fun reset() {
            instantCalls = 0
        }
    }
}
