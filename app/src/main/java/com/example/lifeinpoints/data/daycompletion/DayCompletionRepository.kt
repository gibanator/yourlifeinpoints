package com.example.lifeinpoints.data.daycompletion

import androidx.room.withTransaction
import com.example.lifeinpoints.calendar.DayInMonth
import com.example.lifeinpoints.data.AppDatabase
import com.example.lifeinpoints.data.pending.PendingSyncRepository
import com.example.lifeinpoints.data.pending.SyncEntityType
import com.example.lifeinpoints.data.sync.SyncScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DayCompletionRepository @Inject constructor(
    private val database: AppDatabase,
    private val dao: DayCompletionDao,
    private val syncScheduler: SyncScheduler,
    private val pendingSyncRepository: PendingSyncRepository
) {

    suspend fun getCompletedEntity(date: String): DayCompletionEntity? =
        dao.getByDate(date)

    suspend fun markCompleted(date: String, xpEarned: Int) {
        database.withTransaction {
            val existing = dao.getByDate(date)

            if (existing == null) {
                dao.insert(
                    DayCompletionEntity(
                        date = date,
                        xpEarned = xpEarned,
                        isDeleted = false,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } else {
                dao.upsert(
                    existing.copy(
                        xpEarned = xpEarned,
                        isDeleted = false,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }

            pendingSyncRepository.enqueueKey(
                type = SyncEntityType.DAY_COMPLETION,
                syncKey = date
            )
        }

        syncScheduler.enqueueSync()
    }

    suspend fun unmarkCompleted(date: String) {
        database.withTransaction {
            dao.markDeleted(
                date = date,
                updatedAt = System.currentTimeMillis()
            )

            pendingSyncRepository.enqueueKey(
                type = SyncEntityType.DAY_COMPLETION,
                syncKey = date
            )
        }

        syncScheduler.enqueueSync()
    }

    suspend fun isCompleted(date: String): Boolean =
        dao.exists(date)

    fun observeDayCompletion(date: String): Flow<Boolean> =
        dao.observeByDate(date).map { entity ->
            entity != null && !entity.isDeleted
        }

    fun observeAllChanges(): Flow<List<DayCompletionEntity>> =
        dao.observeAllCompletedDays()

    fun observeYear(
        year: Int
    ): Flow<Map<LocalDate, DayInMonth.CompletionCategory>> {
        val from = "$year-01-01"
        val to = "$year-12-31"

        return dao.observeRange(from, to).map { rows ->
            rows
                .filterNot { it.isDeleted }
                .associate { row ->
                    LocalDate.parse(row.date) to
                            DayInMonth.CompletionCategory.COMPLETED
                }
        }
    }

    suspend fun applyRemote(entity: DayCompletionEntity) {
        dao.upsert(entity)
    }

    suspend fun applyRemoteDelete(date: String) {
        dao.deleteLocal(date)
    }
}