package com.faustino.ritmocontrol.data.repository

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.faustino.ritmocontrol.data.local.CategoryDao
import com.faustino.ritmocontrol.data.local.CategoryEntity
import com.faustino.ritmocontrol.data.local.RitmoControlDatabase
import com.faustino.ritmocontrol.data.local.TrackedActivityDao
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TrackedActivityRepositoryImplTest {

    private lateinit var database: RitmoControlDatabase
    private lateinit var activityDao: TrackedActivityDao
    private lateinit var categoryDao: CategoryDao
    private lateinit var repository: TrackedActivityRepositoryImpl

    private val categoryId = UUID.fromString("00000000-0000-0000-0000-00000000000a")
    private val otherCategoryId = UUID.fromString("00000000-0000-0000-0000-00000000000b")

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            RitmoControlDatabase::class.java
        ).allowMainThreadQueries().build()
        database.openHelper.writableDatabase.execSQL("PRAGMA foreign_keys = ON")
        activityDao = database.trackedActivityDao()
        categoryDao = database.categoryDao()
        repository = TrackedActivityRepositoryImpl(activityDao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `create guarda la categoria indicada`() = runBlocking {
        insertCategory(categoryId, "Deporte")

        val activity = repository.create(
            name = "Correr",
            color = 0xFFE53935,
            categoryId = categoryId
        )

        assertEquals(categoryId, activity.categoryId)
        assertEquals(categoryId, repository.getById(activity.id)?.categoryId)
    }

    @Test
    fun `create sin categoria deja categoryId nulo`() = runBlocking {
        val activity = repository.create(name = "Correr", color = 0xFFE53935)

        assertNull(activity.categoryId)
        assertNull(repository.getById(activity.id)?.categoryId)
    }

    @Test
    fun `update cambia la categoria de la actividad`() = runBlocking {
        insertCategory(categoryId, "Deporte")
        insertCategory(otherCategoryId, "Estudio")
        val activity = repository.create("Correr", 0xFFE53935, categoryId)

        val updated = activity.copy(
            name = "Estudiar",
            color = 0xFF43A047,
            categoryId = otherCategoryId
        )
        repository.update(updated)

        assertEquals(updated, repository.getById(activity.id))
    }

    @Test
    fun `update puede quitar la categoria`() = runBlocking {
        insertCategory(categoryId, "Deporte")
        val activity = repository.create("Correr", 0xFFE53935, categoryId)

        repository.update(activity.copy(categoryId = null))

        assertNull(repository.getById(activity.id)?.categoryId)
    }

    @Test
    fun `no se puede borrar una categoria referenciada`() = runBlocking {
        insertCategory(categoryId, "Deporte")
        val activity = repository.create("Correr", 0xFFE53935, categoryId)

        assertThrows(SQLiteConstraintException::class.java) {
            database.openHelper.writableDatabase.execSQL(
                "DELETE FROM categories WHERE id = ?",
                arrayOf<Any?>(categoryId.toString())
            )
        }
        assertEquals(categoryId, repository.getById(activity.id)?.categoryId)
    }

    private suspend fun insertCategory(id: UUID, name: String) {
        categoryDao.insert(
            CategoryEntity(
                id = id,
                name = name,
                color = 0xFF000000
            )
        )
    }
}
