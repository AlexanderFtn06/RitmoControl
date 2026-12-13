package com.faustino.ritmocontrol.ui.history

import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.activities.FakeTrackedActivityRepository
import com.faustino.ritmocontrol.ui.timer.FakeClock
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
            FakeClock(),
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

    @Test
    fun `abrir un registro manual usa ahora y una hora antes`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        val archived = activityB.copy(isArchived = true)
        activityRepository.setActivities(listOf(activityA, archived))
        val clock = FakeClock()
        val viewModel = createViewModel(
            timeRepository,
            activityRepository,
            clock = clock
        )
        runCurrent()

        viewModel.onEvent(HistoryEvent.AddClicked)
        runCurrent()

        val editor = viewModel.uiState.value.editor
        assertNotNull(editor)
        assertFalse(editor!!.isEditing)
        assertEquals(listOf(activityA), editor.activities)
        assertEquals(activityA.id, editor.selectedActivityId)
        assertEquals(LocalDate.of(2026, 1, 1), editor.startDate)
        assertEquals(LocalTime.of(9, 0), editor.startTime)
        assertEquals(LocalDate.of(2026, 1, 1), editor.endDate)
        assertEquals(LocalTime.of(10, 0), editor.endTime)
    }

    @Test
    fun `guardar un registro manual crea el registro con las horas locales`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA, activityB))
        val viewModel = createViewModel(timeRepository, activityRepository)
        runCurrent()

        viewModel.onEvent(HistoryEvent.AddClicked)
        viewModel.onEvent(HistoryEvent.ActivitySelected(activityB.id))
        viewModel.onEvent(HistoryEvent.StartTimeChanged(LocalTime.of(9, 15)))
        viewModel.onEvent(HistoryEvent.EndTimeChanged(LocalTime.of(10, 30)))
        viewModel.onEvent(HistoryEvent.SaveClicked)
        runCurrent()

        val entry = timeRepository.allEntries().single()
        assertEquals(activityB.id, entry.activityId)
        assertEquals(Instant.parse("2026-01-01T09:15:00Z"), entry.startTime)
        assertEquals(Instant.parse("2026-01-01T10:30:00Z"), entry.endTime)
        assertNull(viewModel.uiState.value.editor)
    }

    @Test
    fun `guardar con fin anterior al inicio muestra error y no escribe`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        val viewModel = createViewModel(timeRepository, activityRepository)
        runCurrent()

        viewModel.onEvent(HistoryEvent.AddClicked)
        viewModel.onEvent(HistoryEvent.StartTimeChanged(LocalTime.of(11, 0)))
        viewModel.onEvent(HistoryEvent.SaveClicked)
        runCurrent()

        assertTrue(timeRepository.allEntries().isEmpty())
        assertEquals(
            HistoryEditorError.INVALID_RANGE,
            viewModel.uiState.value.editor?.error
        )
    }

    @Test
    fun `guardar un registro solapado muestra el error en el editor`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA.id, "2026-01-01T09:30:00Z", "2026-01-01T10:30:00Z"))
        )
        val viewModel = createViewModel(timeRepository, activityRepository)
        runCurrent()

        viewModel.onEvent(HistoryEvent.AddClicked)
        viewModel.onEvent(HistoryEvent.SaveClicked)
        runCurrent()

        assertEquals(
            HistoryEditorError.OVERLAP,
            viewModel.uiState.value.editor?.error
        )
        assertEquals(1, timeRepository.allEntries().size)
    }

    @Test
    fun `editar un registro que cruza medianoche carga el registro completo`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA, activityB))
        val original = entry(
            activityA.id,
            "2026-01-01T23:30:00Z",
            "2026-01-02T00:30:00Z"
        )
        timeRepository.setEntries(listOf(original))
        val viewModel = createViewModel(timeRepository, activityRepository)
        runCurrent()

        viewModel.onEvent(HistoryEvent.EditClicked(original.id))
        runCurrent()

        val editor = viewModel.uiState.value.editor
        assertNotNull(editor)
        assertTrue(editor!!.isEditing)
        assertEquals(LocalDate.of(2026, 1, 1), editor.startDate)
        assertEquals(LocalTime.of(23, 30), editor.startTime)
        assertEquals(LocalDate.of(2026, 1, 2), editor.endDate)
        assertEquals(LocalTime.of(0, 30), editor.endTime)

        viewModel.onEvent(HistoryEvent.ActivitySelected(activityB.id))
        viewModel.onEvent(HistoryEvent.EndTimeChanged(LocalTime.of(1, 0)))
        viewModel.onEvent(HistoryEvent.SaveClicked)
        runCurrent()

        val updated = timeRepository.allEntries().single()
        assertEquals(activityB.id, updated.activityId)
        assertEquals(Instant.parse("2026-01-01T23:30:00Z"), updated.startTime)
        assertEquals(Instant.parse("2026-01-02T01:00:00Z"), updated.endTime)
    }

    @Test
    fun `editar mantiene la actividad archivada actual y ofrece las no archivadas`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        val archived = activityA.copy(isArchived = true)
        val original = entry(
            archived.id,
            "2026-01-01T10:00:00Z",
            "2026-01-01T11:00:00Z"
        )
        activityRepository.setActivities(listOf(archived, activityB))
        timeRepository.setEntries(listOf(original))
        val viewModel = createViewModel(timeRepository, activityRepository)
        runCurrent()

        viewModel.onEvent(HistoryEvent.EditClicked(original.id))
        runCurrent()

        val editor = viewModel.uiState.value.editor
        assertNotNull(editor)
        assertEquals(archived.id, editor!!.selectedActivityId)
        assertEquals(
            setOf(archived.id, activityB.id),
            editor.activities.map { it.id }.toSet()
        )
    }

    @Test
    fun `eliminar pide confirmacion y borra el registro completo`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA.id, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z"))
        )
        val viewModel = createViewModel(timeRepository, activityRepository)
        runCurrent()

        val row = viewModel.uiState.value.days.single().entries.single()
        viewModel.onEvent(HistoryEvent.DeleteClicked(row))
        runCurrent()

        assertNotNull(viewModel.uiState.value.pendingDelete)
        assertEquals(1, timeRepository.allEntries().size)

        viewModel.onEvent(HistoryEvent.ConfirmDelete)
        runCurrent()

        assertNull(viewModel.uiState.value.pendingDelete)
        assertTrue(timeRepository.allEntries().isEmpty())
    }

    @Test
    fun `cancelar el borrado conserva el registro`() = runTest {
        val timeRepository = FakeTimeEntryRepository()
        val activityRepository = FakeTrackedActivityRepository()
        activityRepository.setActivities(listOf(activityA))
        timeRepository.setEntries(
            listOf(entry(activityA.id, "2026-01-01T10:00:00Z", "2026-01-01T11:00:00Z"))
        )
        val viewModel = createViewModel(timeRepository, activityRepository)
        runCurrent()

        val row = viewModel.uiState.value.days.single().entries.single()
        viewModel.onEvent(HistoryEvent.DeleteClicked(row))
        viewModel.onEvent(HistoryEvent.DismissDelete)
        runCurrent()

        assertNull(viewModel.uiState.value.pendingDelete)
        assertEquals(1, timeRepository.allEntries().size)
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
        zoneId: ZoneId = ZoneOffset.UTC,
        clock: FakeClock = FakeClock()
    ): HistoryViewModel {
        val viewModel = HistoryViewModel(timeRepository, activityRepository, clock, zoneId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        return viewModel
    }
}
