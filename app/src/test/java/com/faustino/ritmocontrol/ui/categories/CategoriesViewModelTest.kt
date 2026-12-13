package com.faustino.ritmocontrol.ui.categories

import com.faustino.ritmocontrol.domain.Category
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
class CategoriesViewModelTest {

    private val activeCategory = Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        name = "Deporte",
        color = 0xFF112233L
    )

    private val archivedCategory = Category(
        id = UUID.fromString("00000000-0000-0000-0000-000000000002"),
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
        val viewModel = CategoriesViewModel(FakeCategoryRepository())

        assertTrue(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.categories.isEmpty())
    }

    @Test
    fun `por defecto carga solo las categorias activas`() = runTest {
        val repository = FakeCategoryRepository()
        repository.setCategories(listOf(activeCategory, archivedCategory))
        val viewModel = createViewModel(repository)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.showArchived)
        assertEquals(listOf(activeCategory), state.categories)
    }

    @Test
    fun `al mostrar archivadas carga todas las categorias`() = runTest {
        val repository = FakeCategoryRepository()
        repository.setCategories(listOf(activeCategory, archivedCategory))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(CategoriesEvent.ShowArchivedChanged(true))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showArchived)
        assertEquals(2, state.categories.size)
    }

    @Test
    fun `agregar abre el editor vacio con el color por defecto`() = runTest {
        val viewModel = createViewModel(FakeCategoryRepository())
        advanceUntilIdle()

        viewModel.onEvent(CategoriesEvent.AddClicked)
        advanceUntilIdle()

        val editor = viewModel.uiState.value.editor
        assertTrue(editor != null)
        assertFalse(editor!!.isEditing)
        assertEquals("", editor.name)
        assertEquals(DEFAULT_CATEGORY_COLOR, editor.color)
        assertFalse(editor.nameError)
    }

    @Test
    fun `guardar crea la categoria con el nombre recortado`() = runTest {
        val repository = FakeCategoryRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(CategoriesEvent.AddClicked)
        viewModel.onEvent(CategoriesEvent.NameChanged("  Ejercicio  "))
        viewModel.onEvent(CategoriesEvent.ColorChanged(0xFF00FF00L))
        viewModel.onEvent(CategoriesEvent.SaveClicked)
        advanceUntilIdle()

        assertEquals(1, repository.created.size)
        assertEquals("Ejercicio", repository.created.single().name)
        assertEquals(0xFF00FF00L, repository.created.single().color)
        assertNull(viewModel.uiState.value.editor)
        assertEquals(listOf("Ejercicio"), viewModel.uiState.value.categories.map { it.name })
    }

    @Test
    fun `guardar un nombre vacio muestra error y no crea nada`() = runTest {
        val repository = FakeCategoryRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(CategoriesEvent.AddClicked)
        viewModel.onEvent(CategoriesEvent.NameChanged("   "))
        viewModel.onEvent(CategoriesEvent.SaveClicked)
        advanceUntilIdle()

        assertTrue(repository.created.isEmpty())
        val editor = viewModel.uiState.value.editor
        assertTrue(editor != null)
        assertTrue(editor!!.nameError)
    }

    @Test
    fun `editar actualiza el nombre y el color`() = runTest {
        val repository = FakeCategoryRepository()
        repository.setCategories(listOf(activeCategory))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(CategoriesEvent.EditClicked(activeCategory))
        viewModel.onEvent(CategoriesEvent.NameChanged("Salud"))
        viewModel.onEvent(CategoriesEvent.ColorChanged(0xFF0000FFL))
        viewModel.onEvent(CategoriesEvent.SaveClicked)
        advanceUntilIdle()

        val updated = repository.updated.single()
        assertEquals(activeCategory.id, updated.id)
        assertEquals("Salud", updated.name)
        assertEquals(0xFF0000FFL, updated.color)
        assertFalse(updated.isArchived)
        assertNull(viewModel.uiState.value.editor)
    }

    @Test
    fun `archivar llama al repositorio con el nuevo estado`() = runTest {
        val repository = FakeCategoryRepository()
        repository.setCategories(listOf(activeCategory))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(CategoriesEvent.ToggleArchived(activeCategory))
        advanceUntilIdle()

        assertEquals(listOf(activeCategory.id to true), repository.archivedChanges)
        assertTrue(viewModel.uiState.value.categories.isEmpty())
    }

    @Test
    fun `desarchivar llama al repositorio con el nuevo estado`() = runTest {
        val repository = FakeCategoryRepository()
        repository.setCategories(listOf(archivedCategory))
        val viewModel = createViewModel(repository)
        viewModel.onEvent(CategoriesEvent.ShowArchivedChanged(true))
        advanceUntilIdle()

        viewModel.onEvent(CategoriesEvent.ToggleArchived(archivedCategory))
        advanceUntilIdle()

        assertEquals(listOf(archivedCategory.id to false), repository.archivedChanges)
    }

    @Test
    fun `cancelar cierra el editor sin escribir`() = runTest {
        val repository = FakeCategoryRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onEvent(CategoriesEvent.AddClicked)
        viewModel.onEvent(CategoriesEvent.DismissEditor)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.editor)
        assertTrue(repository.created.isEmpty())
    }

    private fun TestScope.createViewModel(
        repository: FakeCategoryRepository
    ): CategoriesViewModel {
        val viewModel = CategoriesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        return viewModel
    }
}
