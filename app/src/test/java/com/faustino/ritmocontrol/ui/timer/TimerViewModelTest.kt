package com.faustino.ritmocontrol.ui.timer

import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.activities.FakeTrackedActivityRepository
import java.time.Duration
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
            FakeClock()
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

    private fun TestScope.createViewModel(
        timeRepository: FakeTimeEntryRepository,
        activityRepository: FakeTrackedActivityRepository,
        clock: FakeClock
    ): TimerViewModel {
        val viewModel = TimerViewModel(timeRepository, activityRepository, clock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        return viewModel
    }
}
