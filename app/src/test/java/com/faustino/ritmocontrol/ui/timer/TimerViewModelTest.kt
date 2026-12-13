package com.faustino.ritmocontrol.ui.timer

import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.activities.FakeTrackedActivityRepository
import com.faustino.ritmocontrol.ui.history.HistoryViewModel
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModelTest {

    private val activityA = TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        name = "Correr",
        color = 0xFFE53935
    )

    private val archivedActivity = TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
        name = "Dormir",
        color = 0xFF43A047,
        isArchived = true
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
    fun `el estado inicial esta cargando`() {
        val viewModel = TimerViewModel(
            FakeTimeEntryRepository(),
            FakeTrackedActivityRepository(),
            FakeClock(),
            ZoneOffset.UTC
        )

        assertTrue(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.activities.isEmpty())
    }

    @Test
    fun `muestra las no archivadas y la activa aunque este archivada`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        val archivedActive = activityC.copy(isArchived = true)
        activityRepository.setActivities(
            listOf(activityA, archivedActivity, archivedActive)
        )
        timeRepository.start(archivedActive.id, clock.instant())

        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(
            listOf(activityA.id, archivedActive.id),
            state.activities.map { it.id }
        )
        assertTrue(
            state.activities.single { it.id == archivedActive.id }.isActive
        )
    }

    @Test
    fun `iniciar activa la actividad y usa el reloj`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        assertNull(timeRepository.activeEntry())

        viewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()

        val active = timeRepository.activeEntry()
        assertNotNull(active)
        assertEquals(activityA.id, active!!.activityId)
        assertEquals(clock.instant(), active.startTime)
        assertTrue(
            viewModel.uiState.value.activities.single { it.id == activityA.id }.isActive
        )
    }

    @Test
    fun `el tiempo transcurrido se recalcula y avanza cada segundo`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        viewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()

        clock.advanceBy(Duration.ofSeconds(5))
        advanceTimeBy(1_000)
        runCurrent()

        val item = viewModel.uiState.value.activities.single { it.id == activityA.id }
        assertEquals(5L, item.elapsedSeconds)
        assertEquals(5L, item.todaySeconds)
    }

    @Test
    fun `detener cierra la entrada activa`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        viewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()
        clock.advanceBy(Duration.ofSeconds(20))
        val stoppedAt = clock.instant()

        viewModel.onEvent(TimerEvent.StopClicked)
        runCurrent()

        assertNull(timeRepository.activeEntry())
        assertEquals(stoppedAt, timeRepository.entriesFor(activityA.id).single().endTime)
        val item = viewModel.uiState.value.activities.single { it.id == activityA.id }
        assertFalse(item.isActive)
        assertEquals(0L, item.elapsedSeconds)
    }

    @Test
    fun `iniciar otra actividad detiene la anterior y activa la nueva`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA, activityC))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        viewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()
        clock.advanceBy(Duration.ofSeconds(30))
        val switchedAt = clock.instant()

        viewModel.onEvent(TimerEvent.StartClicked(activityC.id))
        runCurrent()

        val active = timeRepository.activeEntry()
        assertNotNull(active)
        assertEquals(activityC.id, active!!.activityId)
        assertEquals(switchedAt, active.startTime)
        assertEquals(switchedAt, timeRepository.entriesFor(activityA.id).single().endTime)

        val state = viewModel.uiState.value
        val first = state.activities.single { it.id == activityA.id }
        val second = state.activities.single { it.id == activityC.id }
        assertFalse(first.isActive)
        assertTrue(second.isActive)
        assertEquals(0L, second.elapsedSeconds)
    }

    @Test
    fun `al recrear el viewmodel el cronometro continua`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val firstViewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        firstViewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()
        clock.advanceBy(Duration.ofSeconds(42))

        val secondViewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        val item = secondViewModel.uiState.value.activities.single { it.id == activityA.id }
        assertTrue(item.isActive)
        assertEquals(42L, item.elapsedSeconds)
    }

    @Test
    fun `el total de hoy coincide con el acumulado y la sesion en curso en cada tick`() = runTest {
        val clock = FakeClock(Instant.parse("2026-01-01T10:00:00.400Z"))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        viewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()
        clock.advanceBy(Duration.ofMillis(5_600))
        advanceTimeBy(1_000)
        runCurrent()

        viewModel.onEvent(TimerEvent.StopClicked)
        runCurrent()
        val accumulated = viewModel.uiState.value.activities
            .single { it.id == activityA.id }
            .todaySeconds

        viewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()

        repeat(3) { index ->
            clock.advanceBy(Duration.ofMillis(1_600))
            advanceTimeBy(1_000)
            runCurrent()

            val item = viewModel.uiState.value.activities.single { it.id == activityA.id }
            assertEquals(
                "tick ${index + 1}",
                accumulated + item.elapsedSeconds,
                item.todaySeconds
            )
        }
    }

    @Test
    fun `el total del historial coincide con el hoy`() = runTest {
        val clock = FakeClock(Instant.parse("2026-01-01T10:00:00.400Z"))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val timerViewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        timerViewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()
        clock.advanceBy(Duration.ofMillis(5_600))
        advanceTimeBy(1_000)
        runCurrent()
        timerViewModel.onEvent(TimerEvent.StopClicked)
        runCurrent()

        timerViewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()
        clock.advanceBy(Duration.ofMillis(3_600))
        advanceTimeBy(1_000)
        runCurrent()
        timerViewModel.onEvent(TimerEvent.StopClicked)
        runCurrent()

        val historyViewModel = HistoryViewModel(
            timeRepository,
            activityRepository,
            clock,
            ZoneOffset.UTC
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            historyViewModel.uiState.collect {}
        }
        runCurrent()

        val timerToday = timerViewModel.uiState.value.activities
            .single { it.id == activityA.id }
            .todaySeconds
        val historyToday = historyViewModel.uiState.value.days
            .single { it.date == LocalDate.of(2026, 1, 1) }
            .totalSeconds

        assertEquals(historyToday, timerToday)
    }

    @Test
    fun `muestra el total de hoy por actividad incluyendo la sesion activa`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA, activityC))
        timeRepository.setEntries(
            listOf(
                TimeEntry(
                    id = UUID.randomUUID(),
                    activityId = activityA.id,
                    startTime = Instant.parse("2026-01-01T08:00:00Z"),
                    endTime = Instant.parse("2026-01-01T09:00:00Z")
                ),
                TimeEntry(
                    id = UUID.randomUUID(),
                    activityId = activityA.id,
                    startTime = Instant.parse("2026-01-01T09:00:00Z"),
                    endTime = null
                ),
                TimeEntry(
                    id = UUID.randomUUID(),
                    activityId = activityC.id,
                    startTime = Instant.parse("2026-01-01T07:00:00Z"),
                    endTime = Instant.parse("2026-01-01T07:30:00Z")
                )
            )
        )
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        val activities = viewModel.uiState.value.activities.associateBy { it.id }
        assertEquals(7_200L, activities.getValue(activityA.id).todaySeconds)
        assertEquals(1_800L, activities.getValue(activityC.id).todaySeconds)
    }

    @Test
    fun `el total de hoy de la actividad activa avanza cada segundo`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        viewModel.onEvent(TimerEvent.StartClicked(activityA.id))
        runCurrent()
        clock.advanceBy(Duration.ofSeconds(7))
        advanceTimeBy(1_000)
        runCurrent()

        val item = viewModel.uiState.value.activities.single { it.id == activityA.id }
        assertEquals(7L, item.elapsedSeconds)
        assertEquals(7L, item.todaySeconds)
    }

    @Test
    fun `una sesion activa empezada ayer solo suma la parte de hoy`() = runTest {
        val clock = FakeClock(Instant.parse("2026-01-02T00:30:00Z"))
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(
                TimeEntry(
                    id = UUID.randomUUID(),
                    activityId = activityA.id,
                    startTime = Instant.parse("2026-01-01T23:00:00Z"),
                    endTime = null
                )
            )
        )
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        val item = viewModel.uiState.value.activities.single { it.id == activityA.id }
        assertEquals(5_400L, item.elapsedSeconds)
        assertEquals(1_800L, item.todaySeconds)
    }

    @Test
    fun `los registros cerrados de ayer no suman al total de hoy`() = runTest {
        val clock = FakeClock()
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(
                TimeEntry(
                    id = UUID.randomUUID(),
                    activityId = activityA.id,
                    startTime = Instant.parse("2025-12-31T10:00:00Z"),
                    endTime = Instant.parse("2025-12-31T11:00:00Z")
                )
            )
        )
        val viewModel = createViewModel(timeRepository, activityRepository, clock)
        runCurrent()

        val item = viewModel.uiState.value.activities.single { it.id == activityA.id }
        assertEquals(0L, item.todaySeconds)
    }

    private fun TestScope.createViewModel(
        timeRepository: FakeTimeEntryRepository,
        activityRepository: FakeTrackedActivityRepository,
        clock: FakeClock,
        zoneId: ZoneId = ZoneOffset.UTC
    ): TimerViewModel {
        val viewModel = TimerViewModel(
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
}
