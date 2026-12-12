package com.faustino.ritmocontrol.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.faustino.ritmocontrol.data.local.RitmoControlDatabase
import com.faustino.ritmocontrol.data.local.TimeEntryDao
import com.faustino.ritmocontrol.data.local.TrackedActivityDao
import com.faustino.ritmocontrol.data.local.TrackedActivityEntity
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TimeEntryRepositoryImplTest {

    private lateinit var database: RitmoControlDatabase
    private lateinit var repository: TimeEntryRepositoryImpl
    private lateinit var activityDao: TrackedActivityDao
    private lateinit var timeEntryDao: TimeEntryDao

    private val activityA = TrackedActivityEntity(
        id = UUID.fromString("00000000-0000-0000-0000-00000000000a"),
        name = "Correr",
        color = 0xFFE53935
    )
    private val activityB = TrackedActivityEntity(
        id = UUID.fromString("00000000-0000-0000-0000-00000000000b"),
        name = "Leer",
        color = 0xFF43A047
    )
    private val t0 = Instant.parse("2026-01-01T10:00:00Z")

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            RitmoControlDatabase::class.java
        ).allowMainThreadQueries().build()
        activityDao = database.trackedActivityDao()
        timeEntryDao = database.timeEntryDao()
        repository = TimeEntryRepositoryImpl(database, timeEntryDao)
        runBlocking {
            activityDao.insert(activityA)
            activityDao.insert(activityB)
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `start crea una entrada activa`() = runBlocking {
        val entry = repository.start(activityA.id, t0)

        assertEquals(activityA.id, entry.activityId)
        assertEquals(t0, entry.startTime)
        assertNull(entry.endTime)

        val active = timeEntryDao.getActive()
        assertNotNull(active)
        assertEquals(entry.id, active!!.id)
    }

    @Test
    fun `start con otra activa cierra la anterior y deja una sola activa`() = runBlocking {
        val first = repository.start(activityA.id, t0)
        val t1 = t0.plusSeconds(60)
        val second = repository.start(activityB.id, t1)

        val firstStored = timeEntryDao.getById(first.id)
        assertEquals(t1, firstStored?.endTime)

        val active = timeEntryDao.getActive()
        assertNotNull(active)
        assertEquals(second.id, active!!.id)
        assertEquals(1, countActiveEntries())
    }

    @Test
    fun `start de la misma actividad no reinicia la entrada`() = runBlocking {
        val first = repository.start(activityA.id, t0)
        val second = repository.start(activityA.id, t0.plusSeconds(60))

        assertEquals(first.id, second.id)
        assertEquals(t0, second.startTime)
        assertNull(second.endTime)
        assertEquals(first.id, timeEntryDao.getActive()?.id)
        assertEquals(1, countActiveEntries())
    }

    @Test
    fun `stop cierra la entrada activa`() = runBlocking {
        val started = repository.start(activityA.id, t0)
        val stoppedAt = t0.plusSeconds(90)

        val stopped = repository.stop(stoppedAt)

        assertNotNull(stopped)
        assertEquals(started.id, stopped!!.id)
        assertEquals(stoppedAt, stopped.endTime)
        assertNull(timeEntryDao.getActive())
        assertEquals(stoppedAt, timeEntryDao.getById(started.id)?.endTime)
    }

    @Test
    fun `finishActive nunca deja endTime antes de startTime`() = runBlocking {
        val started = repository.start(activityA.id, t0)
        val beforeStart = t0.minusSeconds(30)

        repository.start(activityB.id, beforeStart)

        val firstStored = timeEntryDao.getById(started.id)
        assertEquals(t0, firstStored?.startTime)
        assertEquals(t0, firstStored?.endTime)
    }

    @Test
    fun `observeOverlapping devuelve las entradas que cruzan el rango`() = runBlocking {
        val first = repository.start(activityA.id, t0)
        val t1 = t0.plusSeconds(60)
        val second = repository.start(activityB.id, t1)

        val overlapping = repository.observeOverlapping(
            t0.plusSeconds(10),
            t1.plusSeconds(10)
        ).first()

        assertEquals(listOf(first.id, second.id), overlapping.map { it.id })
    }

    private fun countActiveEntries(): Int =
        database.query(
            "SELECT COUNT(*) FROM time_entries WHERE endTime IS NULL",
            null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }
}
