package com.example.lifeinpoints.data.pending

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingSyncDao {

    @Insert
    suspend fun insert(entity: PendingSyncEntity)

    @Query("SELECT * FROM pending_sync ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingSyncEntity>

    @Query("DELETE FROM pending_sync WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("""
        SELECT COUNT(*) FROM pending_sync
        WHERE entityType = :entityType
          AND entityId = :entityId
    """)
    suspend fun countByEntity(
        entityType: SyncEntityType,
        entityId: String
    ): Int

    @Query("""
        SELECT COUNT(*) FROM pending_sync
        WHERE entityType = :entityType
          AND syncKey = :syncKey
    """)
    suspend fun countBySyncKey(
        entityType: SyncEntityType,
        syncKey: String
    ): Int

    @Query("SELECT COUNT(*) FROM pending_sync")
    fun observePendingCount(): Flow<Int>
}
