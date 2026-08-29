package com.example.lifeinpoints.data.dailyCategoryProgress

import androidx.room.withTransaction
import com.example.lifeinpoints.data.AppDatabase
import com.example.lifeinpoints.data.pending.SyncEntityType
import com.example.lifeinpoints.data.pending.PendingSyncRepository
import com.example.lifeinpoints.data.sync.SyncScheduler
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DailyCategoryProgressRepositoryNew @Inject constructor(
    private val database: AppDatabase,
    private val dao: DailyCategoryProgressDao,
    private val syncScheduler: SyncScheduler,
    private val pendingSyncRepository: PendingSyncRepository
) {

    fun observeDay(date: String): Flow<List<DailyCategoryProgressEntity>> =
        dao.observeByDate(date)

    suspend fun getByDate(date: String): List<DailyCategoryProgressEntity> =
        dao.getByDate(date)

    suspend fun saveDay(
        date: String,
        rows: List<DailyCategoryProgressEntity>
    ) {
        database.withTransaction {
            dao.rewriteDay(
                date = date,
                rows = rows
            )

            pendingSyncRepository.enqueueKey(
                type = SyncEntityType.DAILY_PROGRESS,
                syncKey = date
            )
        }

        syncScheduler.enqueueSync()
    }

    suspend fun applyRemote(entity: DailyCategoryProgressEntity) {
        dao.upsert(entity)
    }
}