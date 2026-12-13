package com.metrolist.innertube.db.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.metrolist.innertube.db.entities.SpeedDialItem
import kotlinx.coroutines.flow.Flow

/**
 * Real Room @Dao SpeedDialDao ported from StarSound db/daos/SpeedDialDao.kt.
 */
@Dao
interface SpeedDialDao {
    @Query("SELECT * FROM speed_dial_item ORDER BY createDate DESC")
    fun getAll(): Flow<List<SpeedDialItem>>

    @Query("SELECT * FROM speed_dial_item WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SpeedDialItem?

    @Upsert
    suspend fun insert(item: SpeedDialItem)

    @Delete
    suspend fun delete(item: SpeedDialItem)

    @Query("DELETE FROM speed_dial_item WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM speed_dial_item")
    suspend fun clear()
}
