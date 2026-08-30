package com.conquistafoco.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BrainDumpDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: BrainDumpItemEntity)

    @Update
    suspend fun update(item: BrainDumpItemEntity)

    @Query("DELETE FROM brain_dump_items WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM brain_dump_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BrainDumpItemEntity>>
}
