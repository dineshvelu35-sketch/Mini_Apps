package com.rasijyothi.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    /** Primary profile first, then the rest in creation order. */
    @Query("SELECT * FROM profiles ORDER BY is_primary DESC, id ASC")
    fun observeAll(): Flow<List<ProfileEntity>>

    /** Blocking read in id order; for tests and background work only, never the main thread. */
    @Query("SELECT * FROM profiles ORDER BY id ASC")
    fun getAllBlocking(): List<ProfileEntity>

    @Insert
    suspend fun insert(profile: ProfileEntity): Long

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun count(): Int
}
