package com.rasijyothi.app.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A birth profile (the user or a family member). Times are stored as local wall-clock values
 * plus an IANA zone so the original input is never lost; conversion to UT happens in the engine.
 *
 * Schema v2. Columns added in v2 are listed last, in the same order the migration appends them.
 */
@Entity(
    tableName = "profiles",
    indices = [Index(value = ["is_primary"])],
)
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    /** ISO-8601 local date, e.g. 1990-04-14. */
    @ColumnInfo(name = "birth_date")
    val birthDate: String,

    /** ISO-8601 local time, e.g. 06:15:00; null when the birth time is unknown. */
    @ColumnInfo(name = "birth_time")
    val birthTime: String?,

    /** IANA time zone, e.g. Asia/Kolkata. */
    @ColumnInfo(name = "zone_id")
    val zoneId: String,

    @ColumnInfo(name = "latitude")
    val latitude: Double,

    @ColumnInfo(name = "longitude")
    val longitude: Double,

    @ColumnInfo(name = "place_name")
    val placeName: String,

    @ColumnInfo(name = "created_at")
    val createdAtEpochMillis: Long,

    // --- added in v2 ---

    /** Relation to the user (free-form until M5 defines the list); null = not set. */
    @ColumnInfo(name = "relation")
    val relation: String? = null,

    /** True for the user's own profile. */
    @ColumnInfo(name = "is_primary", defaultValue = "0")
    val isPrimary: Boolean = false,
)
