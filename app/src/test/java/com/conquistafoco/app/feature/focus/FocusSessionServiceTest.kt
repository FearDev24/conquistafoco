package com.conquistafoco.app.feature.focus

import com.conquistafoco.app.core.database.FocusSessionDao
import com.conquistafoco.app.core.database.FocusSessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FocusSessionServiceTest {
    @Test fun persistsOneMascotModeForTheWholeSession() = runTest {
        val dao = FakeFocusSessionDao()
        val service = FocusSessionService(dao, nowMillis = { 1_000L }, chooseMode = { MascotFocusMode.POND })
        val started = service.start("Ler", 60)
        val paused = service.setProgress(started, 20, FocusStatus.PAUSED)
        val completed = service.setProgress(paused, 60, FocusStatus.COMPLETED)

        assertEquals("pond", started.mascotFocusMode)
        assertEquals("pond", completed.mascotFocusMode)
        assertEquals("completed", completed.status)
        assertEquals(60, completed.actualDurationSeconds)
    }

    @Test fun cancelledSessionKeepsActualTimeWithoutCompletion() = runTest {
        val dao = FakeFocusSessionDao()
        val service = FocusSessionService(dao, nowMillis = { 2_000L }, chooseMode = { MascotFocusMode.BED })
        val cancelled = service.setProgress(service.start(null, 120), 15, FocusStatus.CANCELLED)

        assertEquals("cancelled", cancelled.status)
        assertEquals(15, cancelled.actualDurationSeconds)
        assertEquals(2_000L, cancelled.endAt)
        assertNull(cancelled.label)
    }
}

private class FakeFocusSessionDao : FocusSessionDao {
    var stored: FocusSessionEntity? = null
    override suspend fun insert(session: FocusSessionEntity) { stored = session }
    override suspend fun update(session: FocusSessionEntity) { stored = session }
    override suspend fun activeSession(): FocusSessionEntity? = stored?.takeIf { it.status in setOf("active", "paused") }
    override fun completedSecondsSince(dayStartMillis: Long): Flow<Long> = flowOf(
        stored?.takeIf { it.status == "completed" }?.actualDurationSeconds ?: 0,
    )
}

