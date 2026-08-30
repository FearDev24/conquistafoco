package com.conquistafoco.app.feature.collection

import com.conquistafoco.app.core.database.DioramaUnlockEntity
import com.conquistafoco.app.core.database.EquippedDecorationEntity
import com.conquistafoco.app.core.database.ProgressionDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressionServiceTest {
    @Test fun `completed focus unlocks crossed thresholds once`() = runTest {
        val dao = FakeProgressionDao(3600L)
        val service = ProgressionService(dao, nowMillis = { 7L })
        assertEquals(listOf("basic_pot", "garden_flower"), service.processCompletedFocus().map { it.itemId })
        assertEquals(emptyList<String>(), service.processCompletedFocus().map { it.itemId })
    }
}

private class FakeProgressionDao(private val total: Long) : ProgressionDao {
    private val unlocks = MutableStateFlow<List<DioramaUnlockEntity>>(emptyList())
    override suspend fun completedFocusSeconds() = total
    override suspend fun insertUnlock(unlock: DioramaUnlockEntity): Long {
        if (unlocks.value.any { it.itemId == unlock.itemId }) return -1L
        unlocks.value = unlocks.value + unlock
        return 1L
    }
    override fun observeUnlocks(): Flow<List<DioramaUnlockEntity>> = unlocks
    override suspend fun equip(item: EquippedDecorationEntity) = Unit
    override suspend fun removeFromSlot(slotId: String, updatedAt: Long) = Unit
    override fun observeEquipped(): Flow<List<EquippedDecorationEntity>> = MutableStateFlow(emptyList())
}
