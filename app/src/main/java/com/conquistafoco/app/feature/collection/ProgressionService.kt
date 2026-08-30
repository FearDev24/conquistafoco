package com.conquistafoco.app.feature.collection

import com.conquistafoco.app.core.database.DioramaUnlockEntity
import com.conquistafoco.app.core.database.EquippedDecorationEntity
import com.conquistafoco.app.core.database.ProgressionDao
import kotlinx.coroutines.flow.Flow

data class UnlockDefinition(val itemId: String, val thresholdSeconds: Long, val name: String, val category: String)

val V1_UNLOCKS = listOf(
    UnlockDefinition("basic_pot", 25 * 60L, "Vaso sereno", "POT"),
    UnlockDefinition("garden_flower", 60 * 60L, "Flor dourada", "FLOWER"),
    UnlockDefinition("shelf_plant", 180 * 60L, "Planta de prateleira", "SHELF_PLANT"),
    UnlockDefinition("garden_statue", 360 * 60L, "Estátua tranquila", "STATUE"),
    UnlockDefinition("wall_warm", 600 * 60L, "Revestimento acolhedor", "WALL_COVERING"),
)

class ProgressionService(private val dao: ProgressionDao, private val nowMillis: () -> Long = System::currentTimeMillis) {
    suspend fun processCompletedFocus(): List<UnlockDefinition> {
        val total = dao.completedFocusSeconds()
        return V1_UNLOCKS.filter { it.thresholdSeconds <= total }.filter {
            dao.insertUnlock(DioramaUnlockEntity(it.itemId, nowMillis(), it.thresholdSeconds)) != -1L
        }
    }

    fun observeUnlocks(): Flow<List<DioramaUnlockEntity>> = dao.observeUnlocks()
    fun observeEquipped(): Flow<List<EquippedDecorationEntity>> = dao.observeEquipped()
    suspend fun equip(slotId: String, itemId: String) = dao.equip(EquippedDecorationEntity(slotId, itemId, nowMillis()))
    suspend fun remove(slotId: String) = dao.removeFromSlot(slotId, nowMillis())
}
