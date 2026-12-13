package com.faustino.ritmocontrol.data.local

import android.database.sqlite.SQLiteConstraintException
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.UUID
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseMigrationTest {

    private val databaseFile = File.createTempFile("ritmocontrol-migration-", ".db")

    @get:Rule
    val migrationTestHelper = MigrationTestHelper(
        instrumentation = InstrumentationRegistry.getInstrumentation(),
        file = databaseFile,
        driver = AndroidSQLiteDriver(),
        databaseClass = RitmoControlDatabase::class
    )

    private val activityId = UUID.fromString("00000000-0000-0000-0000-00000000000a")
    private val entryId = UUID.fromString("00000000-0000-0000-0000-00000000000b")
    private val categoryId = UUID.fromString("00000000-0000-0000-0000-00000000000c")

    @After
    fun tearDown() {
        databaseFile.delete()
        File("${databaseFile.path}-wal").delete()
        File("${databaseFile.path}-shm").delete()
    }

    @Test
    fun `migracion 1 a 2 conserva datos y aplica la clave foranea`() {
        migrationTestHelper.createDatabase(1).use { db ->
            db.prepare(
                "INSERT INTO tracked_activities (id, name, color, isArchived) VALUES (?, ?, ?, ?)"
            ).use { statement ->
                statement.bindText(1, activityId.toString())
                statement.bindText(2, "Correr")
                statement.bindLong(3, 0xFFE53935)
                statement.bindLong(4, 0)
                statement.step()
            }
            db.prepare(
                "INSERT INTO time_entries (id, activityId, startTime, endTime) " +
                    "VALUES (?, ?, ?, ?)"
            ).use { statement ->
                statement.bindText(1, entryId.toString())
                statement.bindText(2, activityId.toString())
                statement.bindLong(3, 1_700_000_000_000L)
                statement.bindLong(4, 1_700_000_360_000L)
                statement.step()
            }
        }

        migrationTestHelper.runMigrationsAndValidate(2, listOf(MIGRATION_1_2)).use { db ->
            db.execSQL("PRAGMA foreign_keys = ON")

            db.prepare(
                "SELECT id, name, color, isArchived, categoryId FROM tracked_activities"
            ).use { statement ->
                assertTrue(statement.step())
                assertEquals(activityId.toString(), statement.getText(0))
                assertEquals("Correr", statement.getText(1))
                assertEquals(0xFFE53935, statement.getLong(2))
                assertEquals(0L, statement.getLong(3))
                assertTrue(statement.isNull(4))
                assertFalse(statement.step())
            }

            db.prepare(
                "SELECT id, activityId, startTime, endTime FROM time_entries"
            ).use { statement ->
                assertTrue(statement.step())
                assertEquals(entryId.toString(), statement.getText(0))
                assertEquals(activityId.toString(), statement.getText(1))
                assertEquals(1_700_000_000_000L, statement.getLong(2))
                assertEquals(1_700_000_360_000L, statement.getLong(3))
                assertFalse(statement.step())
            }

            db.prepare("SELECT COUNT(*) FROM categories").use { statement ->
                assertTrue(statement.step())
                assertEquals(0L, statement.getLong(0))
            }

            db.prepare(
                "INSERT INTO categories (id, name, color, isArchived) VALUES (?, ?, ?, ?)"
            ).use { statement ->
                statement.bindText(1, categoryId.toString())
                statement.bindText(2, "Deporte")
                statement.bindLong(3, 0xFF43A047)
                statement.bindLong(4, 0)
                statement.step()
            }
            db.prepare(
                "UPDATE tracked_activities SET categoryId = ? WHERE id = ?"
            ).use { statement ->
                statement.bindText(1, categoryId.toString())
                statement.bindText(2, activityId.toString())
                statement.step()
            }
            db.prepare(
                "SELECT categoryId FROM tracked_activities WHERE id = ?"
            ).use { statement ->
                statement.bindText(1, activityId.toString())
                assertTrue(statement.step())
                assertEquals(categoryId.toString(), statement.getText(0))
            }

            val exception = assertThrows(SQLiteConstraintException::class.java) {
                db.prepare("DELETE FROM categories WHERE id = ?").use { statement ->
                    statement.bindText(1, categoryId.toString())
                    statement.step()
                }
            }
            assertTrue(exception.message.orEmpty().contains("FOREIGN KEY"))
        }
    }
}
