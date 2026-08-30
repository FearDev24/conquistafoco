package com.conquistafoco.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        FocusSessionEntity::class,
        BrainDumpItemEntity::class,
        DioramaUnlockEntity::class,
        EquippedDecorationEntity::class,
        AppUsageSessionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun brainDumpDao(): BrainDumpDao
    abstract fun progressionDao(): ProgressionDao
}
