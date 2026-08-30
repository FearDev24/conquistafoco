package com.conquistafoco.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: FocusSessionEntity)

    @Update
    suspend fun update(session: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions WHERE status IN ('active', 'paused') ORDER BY startAt DESC LIMIT 1")
    suspend fun activeSession(): FocusSessionEntity?

    @Query("SELECT COALESCE(SUM(actualDurationSeconds), 0) FROM focus_sessions WHERE status = 'completed' AND endAt >= :dayStartMillis")
    fun completedSecondsSince(dayStartMillis: Long): Flow<Long>
}
