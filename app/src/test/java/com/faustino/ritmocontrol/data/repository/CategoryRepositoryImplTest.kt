package com.faustino.ritmocontrol.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.faustino.ritmocontrol.data.local.CategoryDao
import com.faustino.ritmocontrol.data.local.RitmoControlDatabase
import com.faustino.ritmocontrol.domain.Category
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CategoryRepositoryImplTest {

    private lateinit var database: RitmoControlDatabase
    private lateinit var dao: CategoryDao
    private lateinit var repository: CategoryRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            RitmoControlDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.categoryDao()
        repository = CategoryRepositoryImpl(dao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `create guarda una categoria y la devuelve`() = runBlocking {
        val category = repository.create(name = "Deporte", color = 0xFFE53935)

        assertEquals("Deporte", category.name)
        assertEquals(0xFFE53935, category.color)
        assertEquals(false, category.isArchived)
        assertEquals(category, repository.getById(category.id))
        assertEquals(listOf(category), repository.observeActive().first())
    }

    @Test
    fun `update cambia el nombre y el color`() = runBlocking {
        val category = repository.create("Deporte", 0xFFE53935)

        val updated = category.copy(name = "Ejercicio", color = 0xFF43A047)
        repository.update(updated)

        assertEquals(updated, repository.getById(category.id))
    }

    @Test
    fun `archivar la oculta de las activas y desarchivar la restaura`() = runBlocking {
        val category = repository.create("Deporte", 0xFFE53935)

        repository.setArchived(category.id, true)

        val archived = repository.getById(category.id)
        assertEquals(true, archived?.isArchived)
        assertEquals(emptyList<Category>(), repository.observeActive().first())
        assertEquals(listOf(archived), repository.observeAll().first())

        repository.setArchived(category.id, false)

        val restored = repository.getById(category.id)
        assertEquals(false, restored?.isArchived)
        assertEquals(listOf(restored), repository.observeActive().first())
    }

    @Test
    fun `observeAll devuelve las categorias ordenadas por nombre`() = runBlocking {
        val zumba = repository.create("Zumba", 0xFFE53935)
        val ajedrez = repository.create("Ajedrez", 0xFF43A047)
        val archived = repository.create("Dormir", 0xFF0000FF)
        repository.setArchived(archived.id, true)

        assertEquals(
            listOf(ajedrez, zumba),
            repository.observeActive().first()
        )
        assertEquals(
            listOf(ajedrez, archived.copy(isArchived = true), zumba),
            repository.observeAll().first()
        )
    }

    @Test
    fun `getById devuelve null si no existe`() = runBlocking {
        assertNull(repository.getById(UUID.randomUUID()))
    }
}
