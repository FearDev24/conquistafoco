package com.conquistafoco.app.feature.braindump

import com.conquistafoco.app.core.database.BrainDumpDao
import com.conquistafoco.app.core.database.BrainDumpItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class BrainDumpServiceTest {
    @Test
    fun `save trims text and records focus origin as inbox`() = runTest {
        val dao = FakeBrainDumpDao()
        val service = BrainDumpService(dao, nowMillis = { 123L })

        val item = service.save("  lembrar do relatório  ", BrainDumpOrigin.FOCUS)

        assertEquals("lembrar do relatório", item.text)
        assertEquals("focus", item.origin)
        assertEquals("inbox", item.status)
        assertEquals(123L, item.createdAt)
        assertEquals(listOf(item), dao.items.value)
    }

    @Test
    fun `blank text is rejected`() = runTest {
        val service = BrainDumpService(FakeBrainDumpDao())
        try {
            service.save("   ", BrainDumpOrigin.HOME)
            fail("Blank text should be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }

    @Test
    fun `item can be resolved archived and deleted`() = runTest {
        val dao = FakeBrainDumpDao()
        val service = BrainDumpService(dao)
        val item = service.save("ideia", BrainDumpOrigin.HOME)

        service.setStatus(item, BrainDumpStatus.RESOLVED)
        assertEquals("resolved", dao.items.value.single().status)
        service.setStatus(dao.items.value.single(), BrainDumpStatus.ARCHIVED)
        assertEquals("archived", dao.items.value.single().status)
        service.delete(dao.items.value.single())
        assertEquals(emptyList<BrainDumpItemEntity>(), dao.items.value)
    }
}

private class FakeBrainDumpDao : BrainDumpDao {
    val items = MutableStateFlow<List<BrainDumpItemEntity>>(emptyList())
    override suspend fun insert(item: BrainDumpItemEntity) { items.value = listOf(item) + items.value.filterNot { it.id == item.id } }
    override suspend fun update(item: BrainDumpItemEntity) { items.value = items.value.map { if (it.id == item.id) item else it } }
    override suspend fun delete(id: String) { items.value = items.value.filterNot { it.id == id } }
    override fun observeAll(): Flow<List<BrainDumpItemEntity>> = items
}
