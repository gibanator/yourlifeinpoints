package com.example.lifeinpoints.data.pending

import javax.inject.Inject

class PendingSyncRepository @Inject constructor(
    private val dao: PendingSyncDao
) {

    suspend fun enqueueEntity(
        type: SyncEntityType,
        entityId: String
    ) {
        if (dao.countByEntity(type, entityId) == 0) {
            dao.insert(
                PendingSyncEntity(
                    entityType = type,
                    entityId = entityId
                )
            )
        }
    }

    suspend fun enqueueKey(
        type: SyncEntityType,
        syncKey: String
    ) {
        if (dao.countBySyncKey(type, syncKey) == 0) {
            dao.insert(
                PendingSyncEntity(
                    entityType = type,
                    syncKey = syncKey
                )
            )
        }
    }

    suspend fun getAll() = dao.getAll()

    suspend fun remove(ids: List<String>) {
        if (ids.isNotEmpty()) {
            dao.deleteByIds(ids)
        }
    }
}