package com.conquistafoco.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey val id: String,
    val label: String?,
    val plannedDurationSeconds: Long,
    val actualDurationSeconds: Long,
    val startAt: Long,
    val endAt: Long?,
    val status: String,
    val mascotFocusMode: String,
)

@Entity(tableName = "brain_dump_items")
data class BrainDumpItemEntity(
    @PrimaryKey val id: String,
    val text: String,
    val createdAt: Long,
    val origin: String,
    val status: String,
)

@Entity(tableName = "diorama_unlocks")
data class DioramaUnlockEntity(
    @PrimaryKey val itemId: String,
    val unlockedAt: Long,
    val thresholdCompletedFocusSeconds: Long,
)

@Entity(tableName = "equipped_decorations")
data class EquippedDecorationEntity(
    @PrimaryKey val slotId: String,
    val itemId: String?,
    val updatedAt: Long,
)

@Entity(tableName = "app_usage_sessions")
data class AppUsageSessionEntity(
    @PrimaryKey val id: String,
    val packageName: String,
    val startAt: Long,
    val endAt: Long,
    val durationSeconds: Long,
    val alertsTriggeredCsv: String,
)

