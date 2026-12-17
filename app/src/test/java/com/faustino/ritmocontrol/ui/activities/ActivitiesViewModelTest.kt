package com.faustino.ritmocontrol.ui.activities

import com.faustino.ritmocontrol.domain.Category
import com.faustino.ritmocontrol.domain.TrackedActivity
import com.faustino.ritmocontrol.ui.categories.FakeCategoryRepository
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ActivitiesViewModelTest {

    private val activeActivity = TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        name = "Correr",
        color = 0xFF112233L
    )

    private val archivedActivity = TrackedActivity(
        id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
        name = "Dormir",
        color = 0xFF445566L,
        isArchived = true
    )

    private val activeCategory = Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000101"),
        name = "Deporte",
        color = 0xFF112233L
    )

    private val archivedCategory = Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000102"),
        name = "Estudio",
        color = 0xFF445566L,
        isArchived = true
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
        val viewModel = ActivitiesViewModel(
            FakeTrackedActivityRepository(),
            FakeCategoryRepository()
        )

        assertTrue(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.activities.isEmpty())
    }

    @Test
    fun `por defecto carga solo las actividades activas`() = runTest {
        val repository = FakeTrackedActivityRepository()
        repository.setActivities(listOf(activeActivity, archivedActivity))
        val viewModel = createViewModel(repository)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.showArchived)
        assertEquals(listOf(activeActivity), state.activities)
    }

    @Test
    fun `al mostrar archivadas carga todas las actividades`() = runTest {
        val repository = FakeTrackedActivityRepository()
        repository.setActivities(listOf(activeActivity, archivedActivity))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.ShowArchivedChanged(true))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showArchived)
        assertEquals(2, state.activities.size)
    }

    @Test
    fun `las actividades se muestran ordenadas por nombre`() = runTest {
        val repository = FakeTrackedActivityRepository()
        repository.setActivities(
            listOf(
                activeActivity.copy(name = "Zumba"),
                activeActivity.copy(id = UUID.randomUUID(), name = "Ajedrez")
            )
        )
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        assertEquals(
            listOf("Ajedrez", "Zumba"),
            viewModel.uiState.value.activities.map { it.name }
        )
    }

    @Test
    fun `agregar abre el editor vacio con el color por defecto`() = runTest {
        val viewModel = createViewModel(FakeTrackedActivityRepository())
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.AddClicked)
        advanceUntilIdle()

        val editor = viewModel.uiState.value.editor
        assertTrue(editor != null)
        assertFalse(editor!!.isEditing)
        assertEquals("", editor.name)
        assertEquals(DEFAULT_ACTIVITY_COLOR, editor.color)
        assertNull(editor.categoryId)
        assertFalse(editor.nameError)
    }

    @Test
    fun `agregar muestra solo las categorias activas en el selector`() = runTest {
        val categoryRepository = FakeCategoryRepository()
        categoryRepository.setCategories(listOf(activeCategory, archivedCategory))
        val viewModel = createViewModel(
            repository = FakeTrackedActivityRepository(),
            categoryRepository = categoryRepository
        )
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.AddClicked)
        advanceUntilIdle()

        val editor = viewModel.uiState.value.editor
        assertTrue(editor != null)
        assertNull(editor!!.categoryId)
        assertEquals(listOf(activeCategory), editor.categoryOptions)
    }

    @Test
    fun `editar conserva la categoria actual aunque este archivada`() = runTest {
        val activity = activeActivity.copy(categoryId = archivedCategory.id)
        val repository = FakeTrackedActivityRepository()
        repository.setActivities(listOf(activity))
        val categoryRepository = FakeCategoryRepository()
        categoryRepository.setCategories(listOf(activeCategory, archivedCategory))
        val viewModel = createViewModel(repository, categoryRepository)
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.EditClicked(activity))
        advanceUntilIdle()

        val editor = viewModel.uiState.value.editor
        assertTrue(editor != null)
        assertEquals(archivedCategory.id, editor!!.categoryId)
        assertEquals(
            setOf(activeCategory, archivedCategory),
            editor.categoryOptions.toSet()
        )
    }

    @Test
    fun `guardar crea la actividad con el nombre recortado`() = runTest {
        val repository = FakeTrackedActivityRepository()
        val categoryRepository = FakeCategoryRepository()
        categoryRepository.setCategories(listOf(activeCategory))
        val viewModel = createViewModel(repository, categoryRepository)
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.AddClicked)
        viewModel.onEvent(ActivitiesEvent.NameChanged("  Natacion  "))
        viewModel.onEvent(ActivitiesEvent.ColorChanged(0xFF00FF00L))
        viewModel.onEvent(ActivitiesEvent.CategorySelected(activeCategory.id))
        viewModel.onEvent(ActivitiesEvent.SaveClicked)
        advanceUntilIdle()

        assertEquals(1, repository.created.size)
        assertEquals("Natacion", repository.created.single().name)
        assertEquals(0xFF00FF00L, repository.created.single().color)
        assertEquals(activeCategory.id, repository.created.single().categoryId)
        assertNull(viewModel.uiState.value.editor)
        assertEquals(listOf("Natacion"), viewModel.uiState.value.activities.map { it.name })
    }

    @Test
    fun `guardar un nombre vacio muestra error y no crea nada`() = runTest {
        val repository = FakeTrackedActivityRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.AddClicked)
        viewModel.onEvent(ActivitiesEvent.NameChanged("   "))
        viewModel.onEvent(ActivitiesEvent.SaveClicked)
        advanceUntilIdle()

        assertTrue(repository.created.isEmpty())
        val editor = viewModel.uiState.value.editor
        assertTrue(editor != null)
        assertTrue(editor!!.nameError)
    }

    @Test
    fun `editar actualiza el nombre, el color y la categoria`() = runTest {
        val repository = FakeTrackedActivityRepository()
        repository.setActivities(listOf(activeActivity))
        val categoryRepository = FakeCategoryRepository()
        categoryRepository.setCategories(listOf(activeCategory))
        val viewModel = createViewModel(repository, categoryRepository)
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.EditClicked(activeActivity))
        viewModel.onEvent(ActivitiesEvent.NameChanged("Estudiar"))
        viewModel.onEvent(ActivitiesEvent.ColorChanged(0xFF0000FFL))
        viewModel.onEvent(ActivitiesEvent.CategorySelected(activeCategory.id))
        viewModel.onEvent(ActivitiesEvent.SaveClicked)
        advanceUntilIdle()

        val updated = repository.updated.single()
        assertEquals(activeActivity.id, updated.id)
        assertEquals("Estudiar", updated.name)
        assertEquals(0xFF0000FFL, updated.color)
        assertEquals(activeCategory.id, updated.categoryId)
        assertFalse(updated.isArchived)
        assertNull(viewModel.uiState.value.editor)
    }

    @Test
    fun `seleccionar sin categoria limpia la categoria de la actividad`() = runTest {
        val activity = activeActivity.copy(categoryId = activeCategory.id)
        val repository = FakeTrackedActivityRepository()
        repository.setActivities(listOf(activity))
        val categoryRepository = FakeCategoryRepository()
        categoryRepository.setCategories(listOf(activeCategory))
        val viewModel = createViewModel(repository, categoryRepository)
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.EditClicked(activity))
        viewModel.onEvent(ActivitiesEvent.CategorySelected(null))
        viewModel.onEvent(ActivitiesEvent.SaveClicked)
        advanceUntilIdle()

        assertNull(repository.updated.single().categoryId)
    }

    @Test
    fun `archivar llama al repositorio con el nuevo estado`() = runTest {
        val repository = FakeTrackedActivityRepository()
        repository.setActivities(listOf(activeActivity))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.ToggleArchived(activeActivity))
        advanceUntilIdle()

        assertEquals(listOf(activeActivity.id to true), repository.archivedChanges)
        assertTrue(viewModel.uiState.value.activities.isEmpty())
    }

    @Test
    fun `desarchivar llama al repositorio con el nuevo estado`() = runTest {
        val repository = FakeTrackedActivityRepository()
        repository.setActivities(listOf(archivedActivity))
        val viewModel = createViewModel(repository)
        viewModel.onEvent(ActivitiesEvent.ShowArchivedChanged(true))
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.ToggleArchived(archivedActivity))
        advanceUntilIdle()

        assertEquals(listOf(archivedActivity.id to false), repository.archivedChanges)
    }

    @Test
    fun `cancelar cierra el editor sin escribir`() = runTest {
        val repository = FakeTrackedActivityRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(ActivitiesEvent.AddClicked)
        viewModel.onEvent(ActivitiesEvent.DismissEditor)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.editor)
        assertTrue(repository.created.isEmpty())
    }

    @Test
    fun `expone las categorias incluidas las archivadas`() = runTest {
        val categoryRepository = FakeCategoryRepository()
        categoryRepository.setCategories(listOf(activeCategory, archivedCategory))
        val viewModel = createViewModel(
            repository = FakeTrackedActivityRepository(),
            categoryRepository = categoryRepository
        )
        advanceUntilIdle()

        assertEquals(
            setOf(activeCategory, archivedCategory),
            viewModel.uiState.value.categories.toSet()
        )
    }

    private fun TestScope.createViewModel(
        repository: FakeTrackedActivityRepository,
        categoryRepository: FakeCategoryRepository = FakeCategoryRepository()
    ): ActivitiesViewModel {
        val viewModel = ActivitiesViewModel(repository, categoryRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        return viewModel
    }
}
