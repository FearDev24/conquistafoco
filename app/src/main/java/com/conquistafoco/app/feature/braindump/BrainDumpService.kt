package com.conquistafoco.app.feature.braindump

import com.conquistafoco.app.core.database.BrainDumpDao
import com.conquistafoco.app.core.database.BrainDumpItemEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

enum class BrainDumpStatus(val storedValue: String) {
    INBOX("inbox"), RESOLVED("resolved"), ARCHIVED("archived"),
}

enum class BrainDumpOrigin(val storedValue: String) {
    HOME("home"), FOCUS("focus");

    companion object {
        fun fromStoredValue(value: String): BrainDumpOrigin =
            entries.firstOrNull { it.storedValue == value } ?: HOME
    }
}

class BrainDumpService(
    private val dao: BrainDumpDao,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    fun observeAll(): Flow<List<BrainDumpItemEntity>> = dao.observeAll()

    suspend fun save(text: String, origin: BrainDumpOrigin): BrainDumpItemEntity {
        val normalized = text.trim()
        require(normalized.isNotEmpty())
        val item = BrainDumpItemEntity(
            id = UUID.randomUUID().toString(),
            text = normalized,
            createdAt = nowMillis(),
            origin = origin.storedValue,
            status = BrainDumpStatus.INBOX.storedValue,
        )
        dao.insert(item)
        return item
    }

    suspend fun setStatus(item: BrainDumpItemEntity, status: BrainDumpStatus) {
        dao.update(item.copy(status = status.storedValue))
    }

    suspend fun delete(item: BrainDumpItemEntity) = dao.delete(item.id)
}
