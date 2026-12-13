package com.faustino.ritmocontrol.ui.history

import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.activities.FakeTrackedActivityRepository
import com.faustino.ritmocontrol.ui.timer.FakeTimeEntryRepository
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class HistoryViewModelTest {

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
        val viewModel = HistoryViewModel(
            FakeTimeEntryRepository(),
            FakeTrackedActivityRepository(),
            ZoneOffset.UTC
        )

        assertTrue(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.days.isEmpty())
    }

    @Test
    fun `muestra solo los registros cerrados con su actividad`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(
                entry(activityA.id, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z"),
                entry(activityA.id, "2026-01-01T12:00:00Z", null)
            )
        )

        val viewModel = createViewModel(timeRepository, activityRepository, ZoneOffset.UTC)
        runCurrent()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        val day = state.days.single()
        assertEquals(LocalDate.of(2026, 1, 1), day.date)
        assertEquals(3_600L, day.totalSeconds)
        val entry = day.entries.single()
        assertEquals("Correr", entry.activityName)
        assertEquals(activityA.color, entry.activityColor)
        assertEquals(LocalTime.of(10, 0), entry.startTime)
        assertEquals(LocalTime.of(11, 0), entry.endTime)
        assertEquals(3_600L, entry.durationSeconds)
    }

    @Test
    fun `ordena los dias del mas reciente al mas antiguo`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA, activityB))
        timeRepository.setEntries(
            listOf(
                entry(activityA.id, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z"),
                entry(activityB.id, "2026-01-02T12:00:00Z", "2026-01-02T13:00:00Z")
            )
        )

        val viewModel = createViewModel(timeRepository, activityRepository, ZoneOffset.UTC)
        runCurrent()

        assertEquals(
            listOf(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 1)),
            viewModel.uiState.value.days.map { it.date }
        )
    }

    @Test
    fun `un registro que cruza medianoche se muestra en los dos dias`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA.id, "2026-01-01T23:30:00Z", "2026-01-02T00:30:00Z"))
        )

        val viewModel = createViewModel(timeRepository, activityRepository, ZoneOffset.UTC)
        runCurrent()

        val days = viewModel.uiState.value.days
        assertEquals(
            listOf(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 1)),
            days.map { it.date }
        )

        val firstDay = days.single { it.date == LocalDate.of(2026, 1, 1) }
        assertEquals(1_800L, firstDay.totalSeconds)
        assertEquals(LocalTime.of(23, 30), firstDay.entries.single().startTime)
        assertEquals(LocalTime.MIDNIGHT, firstDay.entries.single().endTime)
        assertEquals(1_800L, firstDay.entries.single().durationSeconds)

        val secondDay = days.single { it.date == LocalDate.of(2026, 1, 2) }
        assertEquals(1_800L, secondDay.totalSeconds)
        assertEquals(LocalTime.MIDNIGHT, secondDay.entries.single().startTime)
        assertEquals(LocalTime.of(0, 30), secondDay.entries.single().endTime)
    }

    @Test
    fun `agrupa segun la zona horaria configurada`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA.id, "2026-01-02T02:00:00Z", "2026-01-02T03:00:00Z"))
        )
        val newYork = ZoneId.of("America/New_York")

        val viewModel = createViewModel(timeRepository, activityRepository, newYork)
        runCurrent()

        val day = viewModel.uiState.value.days.single()
        assertEquals(LocalDate.of(2026, 1, 1), day.date)
        assertEquals(LocalTime.of(21, 0), day.entries.single().startTime)
        assertEquals(LocalTime.of(22, 0), day.entries.single().endTime)
    }

    @Test
    fun `las actividades archivadas siguen visibles en el historial`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        val archived = activityA.copy(isArchived = true)
        activityRepository.setActivities(listOf(archived))
        timeRepository.setEntries(
            listOf(entry(archived.id, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z"))
        )

        val viewModel = createViewModel(timeRepository, activityRepository, ZoneOffset.UTC)
        runCurrent()

        val entry = viewModel.uiState.value.days.single().entries.single()
        assertEquals(archived.name, entry.activityName)
        assertEquals(archived.color, entry.activityColor)
    }

    @Test
    fun `sin registros cerrados el estado esta vacio`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA.id, "2026-01-01T12:00:00Z", null))
        )

        val viewModel = createViewModel(timeRepository, activityRepository, ZoneOffset.UTC)
        runCurrent()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isEmpty)
    }

    private fun entry(
        activityId: UUID,
        start: String,
        end: String?
    ): TimeEntry = TimeEntry(
        id = UUID.randomUUID(),
        activityId = activityId,
        startTime = Instant.parse(start),
        endTime = end?.let(Instant::parse)
    )

    private fun TestScope.createViewModel(
        timeRepository: FakeTimeEntryRepository,
        activityRepository: FakeTrackedActivityRepository,
        zoneId: ZoneId
    ): HistoryViewModel {
        val viewModel = HistoryViewModel(timeRepository, activityRepository, zoneId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        return viewModel
    }
}
