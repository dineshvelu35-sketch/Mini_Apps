// pure-kotlin: no Android imports; compiled and tested in the sandbox (tools/sandbox/run_jvm_tests.sh).
package com.rasijyothi.app.data.db

/**
 * Raw SQL for each schema migration, kept free of Android types so it can be checked against
 * a real SQLite database outside Android (tools/check_migration_sql.py) as well as in the
 * Robolectric MigrationTest.
 */
object MigrationSql {

    /**
     * v1 → v2: family profiles.
     * - `relation`: who the profile belongs to (null = not set); used by M5 family profiles.
     * - `is_primary`: the user's own profile. The oldest existing profile becomes primary.
     */
    val FROM_1_TO_2: List<String> = listOf(
        "ALTER TABLE `profiles` ADD COLUMN `relation` TEXT",
        "ALTER TABLE `profiles` ADD COLUMN `is_primary` INTEGER NOT NULL DEFAULT 0",
        "UPDATE `profiles` SET `is_primary` = 1 WHERE `id` = (SELECT MIN(`id`) FROM `profiles`)",
        "CREATE INDEX IF NOT EXISTS `index_profiles_is_primary` ON `profiles` (`is_primary`)",
    )
}
