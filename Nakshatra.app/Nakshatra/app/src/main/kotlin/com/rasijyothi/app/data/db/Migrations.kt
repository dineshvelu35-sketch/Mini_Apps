package com.rasijyothi.app.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** All schema migrations, in order. The SQL itself lives in [MigrationSql]. */
object Migrations {

    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            MigrationSql.FROM_1_TO_2.forEach { statement -> db.execSQL(statement) }
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}
