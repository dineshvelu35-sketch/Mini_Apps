package com.rasijyothi.app.data.db

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real migration test (Robolectric, runs in CI).
 *
 * 1. Builds a v1 database from the exported v1 schema (app/schemas/.../1.json) and inserts rows.
 * 2. Opens it with the real, compiled [AppDatabase] (v2) plus [Migrations.ALL]. Room runs the
 *    migration and then validates the resulting tables against the generated v2 entity code,
 *    so a migration that does not match [ProfileEntity] fails here.
 * 3. Checks that existing data survived and the oldest profile became the primary one.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
    )

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun migrate1To2_keepsRows_andMarksOldestProfilePrimary() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                "INSERT INTO profiles (name, birth_date, birth_time, zone_id, latitude, longitude, " +
                    "place_name, created_at) VALUES ('Meena', '1990-04-14', '06:15:00', " +
                    "'Asia/Kolkata', 13.0827, 80.2707, 'Chennai', 1700000000000)",
            )
            execSQL(
                "INSERT INTO profiles (name, birth_date, birth_time, zone_id, latitude, longitude, " +
                    "place_name, created_at) VALUES ('Arun', '1988-11-02', NULL, " +
                    "'Asia/Kolkata', 9.9252, 78.1198, 'Madurai', 1700000000001)",
            )
            close()
        }

        val db = Room.databaseBuilder(context, AppDatabase::class.java, TEST_DB)
            .addMigrations(*Migrations.ALL)
            .allowMainThreadQueries()
            .build()
        try {
            val rows = db.profileDao().getAllBlocking()
            assertEquals(2, rows.size)

            val meena = rows[0]
            assertEquals("Meena", meena.name)
            assertEquals("06:15:00", meena.birthTime)
            assertEquals(13.0827, meena.latitude, 1e-9)
            assertTrue("oldest profile becomes primary", meena.isPrimary)
            assertNull(meena.relation)

            val arun = rows[1]
            assertEquals("Arun", arun.name)
            assertNull("unknown birth time survives as null", arun.birthTime)
            assertFalse(arun.isPrimary)
        } finally {
            db.close()
        }
    }

    @Test
    fun freshInstall_createsCurrentSchema_andAcceptsInserts() {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            runBlocking {
                db.profileDao().insert(
                    ProfileEntity(
                        name = "Lakshmi",
                        birthDate = "2001-01-26",
                        birthTime = null,
                        zoneId = "Asia/Kolkata",
                        latitude = 12.9716,
                        longitude = 77.5946,
                        placeName = "Bengaluru",
                        createdAtEpochMillis = 1_700_000_000_000,
                        relation = "self",
                        isPrimary = true,
                    ),
                )
                assertEquals(1, db.profileDao().count())
            }
        } finally {
            db.close()
        }
    }

    private companion object {
        const val TEST_DB = "migration-test.db"
    }
}
