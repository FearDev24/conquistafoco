package com.conquistafoco.app.feature.focus

import com.conquistafoco.app.core.database.FocusSessionDao
import com.conquistafoco.app.core.database.FocusSessionEntity
import java.util.UUID
import kotlin.random.Random

enum class FocusStatus(val storedValue: String) {
    ACTIVE("active"), PAUSED("paused"), COMPLETED("completed"), CANCELLED("cancelled"),
}

enum class MascotFocusMode(val storedValue: String) { BED("bed"), POND("pond") }

class FocusSessionService(
    private val dao: FocusSessionDao,
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val chooseMode: () -> MascotFocusMode = {
        if (Random.nextBoolean()) MascotFocusMode.BED else MascotFocusMode.POND
    },
) {
    suspend fun activeSession(): FocusSessionEntity? = dao.activeSession()

    suspend fun start(label: String?, plannedDurationSeconds: Long): FocusSessionEntity {
        require(plannedDurationSeconds > 0)
        val entity = FocusSessionEntity(
            id = UUID.randomUUID().toString(),
            label = label?.trim()?.takeIf(String::isNotEmpty),
            plannedDurationSeconds = plannedDurationSeconds,
            actualDurationSeconds = 0,
            startAt = nowMillis(),
            endAt = null,
            status = FocusStatus.ACTIVE.storedValue,
            mascotFocusMode = chooseMode().storedValue,
        )
        dao.insert(entity)
        return entity
    }

    suspend fun setProgress(session: FocusSessionEntity, elapsedSeconds: Long, status: FocusStatus): FocusSessionEntity {
        val terminal = status == FocusStatus.COMPLETED || status == FocusStatus.CANCELLED
        val updated = session.copy(
            actualDurationSeconds = elapsedSeconds.coerceIn(0, session.plannedDurationSeconds),
            status = status.storedValue,
            endAt = if (terminal) nowMillis() else null,
        )
        dao.update(updated)
        return updated
    }
}
