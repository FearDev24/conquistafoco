package com.conquistafoco.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressionDao {
    @Query("SELECT COALESCE(SUM(actualDurationSeconds), 0) FROM focus_sessions WHERE status = 'completed'")
    suspend fun completedFocusSeconds(): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlock(unlock: DioramaUnlockEntity): Long

    @Query("SELECT * FROM diorama_unlocks ORDER BY thresholdCompletedFocusSeconds")
    fun observeUnlocks(): Flow<List<DioramaUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun equip(item: EquippedDecorationEntity)

    @Query("UPDATE equipped_decorations SET itemId = NULL, updatedAt = :updatedAt WHERE slotId = :slotId")
    suspend fun removeFromSlot(slotId: String, updatedAt: Long)

    @Query("SELECT * FROM equipped_decorations")
    fun observeEquipped(): Flow<List<EquippedDecorationEntity>>
}
