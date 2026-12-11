// pure-kotlin test: runs on a plain JVM (sandbox) and under Gradle.
package com.rasijyothi.app.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MigrationSqlTest {

    @Test
    fun v1ToV2_addsBothColumnsAndTheIndex() {
        val sql = MigrationSql.FROM_1_TO_2
        assertEquals(4, sql.size)
        assertTrue(sql.any { it.contains("ADD COLUMN `relation` TEXT") })
        assertTrue(sql.any { it.contains("ADD COLUMN `is_primary` INTEGER NOT NULL DEFAULT 0") })
        assertTrue(sql.any { it.contains("`index_profiles_is_primary`") })
    }

    @Test
    fun v1ToV2_neverDropsOrRecreatesTheTable() {
        MigrationSql.FROM_1_TO_2.forEach { statement ->
            val upper = statement.uppercase()
            assertTrue("destructive statement: $statement", "DROP " !in upper && "DELETE " !in upper)
        }
    }
}
