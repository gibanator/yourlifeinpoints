package com.example.lifeinpoints.data.pending

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.IOException
import java.util.UUID

@Entity(tableName = "pending_sync")
data class PendingSyncEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val entityType: SyncEntityType,

    val entityId: String? = null,

    val syncKey: String? = null,

    val createdAt: Long = System.currentTimeMillis()
) {
    fun requireEntityId(): String =
        entityId ?: throw IOException("Operation $id has no entityId")
    fun requireSyncKey(): String =
        syncKey ?: throw IOException("Operation $id has no syncKey")
}
