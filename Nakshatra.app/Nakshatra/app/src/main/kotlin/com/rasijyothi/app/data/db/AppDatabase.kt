package com.rasijyothi.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Local database. Version history (exported schemas live in app/schemas/):
 * - v1: profiles (name, birth date/time, zone, coordinates, place, created_at)
 * - v2: profiles.relation, profiles.is_primary + index  (MigrationSql.FROM_1_TO_2)
 *
 * Destructive migration is never enabled: every version bump needs a Migration and a test.
 */
@Database(
    entities = [ProfileEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun profileDao(): ProfileDao

    companion object {
        const val NAME: String = "nakshatra.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, NAME)
                .addMigrations(*Migrations.ALL)
                .build()
    }
}
