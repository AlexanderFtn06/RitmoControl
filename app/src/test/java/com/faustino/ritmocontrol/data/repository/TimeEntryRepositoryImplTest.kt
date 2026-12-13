package com.faustino.ritmocontrol.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.faustino.ritmocontrol.data.local.RitmoControlDatabase
import com.faustino.ritmocontrol.data.local.TimeEntryDao
import com.faustino.ritmocontrol.data.local.TrackedActivityDao
import com.faustino.ritmocontrol.data.local.TrackedActivityEntity
import com.faustino.ritmocontrol.domain.TimeEntry
import com.faustino.ritmocontrol.domain.TimeEntrySaveResult
import com.faustino.ritmocontrol.domain.TimeEntryValidationError
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun `start trunca el inicio a segundos`() = runBlocking {
        val entry = repository.start(activityA.id, t0.plusMillis(900))

        assertEquals(t0, entry.startTime)
        assertEquals(t0, timeEntryDao.getById(entry.id)?.startTime)
    }

    @Test
    fun `stop trunca el fin a segundos`() = runBlocking {
        val started = repository.start(activityA.id, t0.plusMillis(400))
        val stopped = repository.stop(t0.plusSeconds(5).plusMillis(900))

        assertEquals(t0, started.startTime)
        assertEquals(t0.plusSeconds(5), stopped?.endTime)
        assertEquals(t0.plusSeconds(5), timeEntryDao.getById(started.id)?.endTime)
    }

    @Test
    fun `start con otra actividad trunca el fin de la anterior`() = runBlocking {
        val first = repository.start(activityA.id, t0.plusMillis(400))

        repository.start(activityB.id, t0.plusSeconds(5).plusMillis(900))

        assertEquals(t0.plusSeconds(5), timeEntryDao.getById(first.id)?.endTime)
    }

    @Test
    fun `create trunca inicio y fin a segundos`() = runBlocking {
        val entry = success(
            repository.create(
                activityId = activityA.id,
                start = t0.plusMillis(900),
                end = t0.plusSeconds(5).plusMillis(700)
            )
        )

        assertEquals(t0, entry.startTime)
        assertEquals(t0.plusSeconds(5), entry.endTime)
    }

    @Test
    fun `update trunca inicio y fin a segundos`() = runBlocking {
        val entry = success(
            repository.create(activityA.id, t0, t0.plusSeconds(5))
        )

        val updated = success(
            repository.update(
                id = entry.id,
                activityId = activityA.id,
                start = t0.plusSeconds(10).plusMillis(900),
                end = t0.plusSeconds(15).plusMillis(700)
            )
        )

        assertEquals(t0.plusSeconds(10), updated.startTime)
        assertEquals(t0.plusSeconds(15), updated.endTime)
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

    @Test
    fun `observeCompleted devuelve solo cerrados del mas reciente al mas antiguo`() = runBlocking {
        val earlier = success(repository.create(activityA.id, t0, t0.plusSeconds(3600)))
        val later = success(
            repository.create(activityB.id, t0.plusSeconds(7200), t0.plusSeconds(10800))
        )
        repository.start(activityA.id, t0.plusSeconds(14400))

        val completed = repository.observeCompleted().first()

        assertEquals(listOf(later.id, earlier.id), completed.map { it.id })
    }

    @Test
    fun `getById devuelve el registro completo`() = runBlocking {
        val entry = success(
            repository.create(activityA.id, t0, t0.plusSeconds(3600))
        )

        assertEquals(entry, repository.getById(entry.id))
        assertNull(repository.getById(UUID.randomUUID()))
    }

    @Test
    fun `create guarda un registro cerrado`() = runBlocking {
        val entry = success(
            repository.create(activityA.id, t0, t0.plusSeconds(3600))
        )

        assertEquals(activityA.id, entry.activityId)
        assertEquals(t0, entry.startTime)
        assertEquals(t0.plusSeconds(3600), entry.endTime)

        val stored = timeEntryDao.getById(entry.id)
        assertNotNull(stored)
        assertEquals(entry.activityId, stored?.activityId)
        assertEquals(entry.startTime, stored?.startTime)
        assertEquals(entry.endTime, stored?.endTime)
    }

    @Test
    fun `create rechaza un rango invalido`() = runBlocking {
        val result = repository.create(
            activityId = activityA.id,
            start = t0.plusSeconds(3600),
            end = t0
        )

        assertEquals(TimeEntryValidationError.INVALID_RANGE, failure(result))
        assertTrue(repository.observeCompleted().first().isEmpty())
    }

    @Test
    fun `create rechaza el solapamiento con un registro cerrado`() = runBlocking {
        success(repository.create(activityA.id, t0, t0.plusSeconds(3600)))

        val result = repository.create(
            activityId = activityB.id,
            start = t0.plusSeconds(1800),
            end = t0.plusSeconds(5400)
        )

        assertEquals(TimeEntryValidationError.OVERLAP, failure(result))
        assertEquals(1, repository.observeCompleted().first().size)
    }

    @Test
    fun `create rechaza el solapamiento con la sesion activa`() = runBlocking {
        repository.start(activityA.id, t0)

        val result = repository.create(
            activityId = activityB.id,
            start = t0.plusSeconds(1800),
            end = t0.plusSeconds(5400)
        )

        assertEquals(TimeEntryValidationError.OVERLAP, failure(result))
    }

    @Test
    fun `create permite un registro anterior a la sesion activa`() = runBlocking {
        repository.start(activityA.id, t0)

        val result = repository.create(
            activityId = activityB.id,
            start = t0.minusSeconds(7200),
            end = t0.minusSeconds(3600)
        )

        assertTrue(result is TimeEntrySaveResult.Success)
        assertEquals(1, repository.observeCompleted().first().size)
        assertNotNull(timeEntryDao.getActive())
    }

    @Test
    fun `update cambia actividad y horas`() = runBlocking {
        val entry = success(
            repository.create(activityA.id, t0, t0.plusSeconds(3600))
        )
        val newStart = t0.plusSeconds(7200)
        val newEnd = newStart.plusSeconds(1800)

        val updated = success(
            repository.update(entry.id, activityB.id, newStart, newEnd)
        )

        assertEquals(entry.id, updated.id)
        assertEquals(activityB.id, updated.activityId)
        assertEquals(newStart, updated.startTime)
        assertEquals(newEnd, updated.endTime)

        val stored = timeEntryDao.getById(entry.id)
        assertEquals(activityB.id, stored?.activityId)
        assertEquals(newStart, stored?.startTime)
        assertEquals(newEnd, stored?.endTime)
    }

    @Test
    fun `update excluye el propio registro al comprobar solapamiento`() = runBlocking {
        val entry = success(
            repository.create(activityA.id, t0, t0.plusSeconds(3600))
        )

        val result = repository.update(
            id = entry.id,
            activityId = activityA.id,
            start = t0.plusSeconds(600),
            end = t0.plusSeconds(1200)
        )

        assertTrue(result is TimeEntrySaveResult.Success)
    }

    @Test
    fun `update rechaza el solapamiento con otro registro`() = runBlocking {
        val first = success(
            repository.create(activityA.id, t0, t0.plusSeconds(3600))
        )
        success(
            repository.create(
                activityB.id,
                t0.plusSeconds(7200),
                t0.plusSeconds(10800)
            )
        )

        val result = repository.update(
            id = first.id,
            activityId = activityA.id,
            start = t0.plusSeconds(9000),
            end = t0.plusSeconds(12600)
        )

        assertEquals(TimeEntryValidationError.OVERLAP, failure(result))
        val stored = timeEntryDao.getById(first.id)
        assertEquals(t0, stored?.startTime)
        assertEquals(t0.plusSeconds(3600), stored?.endTime)
    }

    @Test
    fun `update rechaza un rango invalido`() = runBlocking {
        val entry = success(
            repository.create(activityA.id, t0, t0.plusSeconds(3600))
        )

        val result = repository.update(
            id = entry.id,
            activityId = activityA.id,
            start = t0.plusSeconds(3600),
            end = t0
        )

        assertEquals(TimeEntryValidationError.INVALID_RANGE, failure(result))
    }

    @Test
    fun `delete elimina el registro`() = runBlocking {
        val entry = success(
            repository.create(activityA.id, t0, t0.plusSeconds(3600))
        )

        repository.delete(entry.id)

        assertNull(timeEntryDao.getById(entry.id))
    }

    private fun countActiveEntries(): Int =
        database.query(
            "SELECT COUNT(*) FROM time_entries WHERE endTime IS NULL",
            null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    private fun success(result: TimeEntrySaveResult): TimeEntry {
        assertTrue(result is TimeEntrySaveResult.Success)
        return (result as TimeEntrySaveResult.Success).entry
    }

    private fun failure(result: TimeEntrySaveResult): TimeEntryValidationError {
        assertTrue(result is TimeEntrySaveResult.Failure)
        return (result as TimeEntrySaveResult.Failure).error
    }
}
