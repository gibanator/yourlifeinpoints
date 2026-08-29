package com.example.lifeinpoints.data.target

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TargetRepository @Inject constructor(
    private val dao: TargetDao,
    private val selectionDao: TargetSelectionDao
) {

    fun observeAll(): Flow<List<TargetEntity>> = dao.observeAll()

    suspend fun getById(id: String): TargetEntity? =
        dao.getById(id)

    suspend fun getSelection(
        targetId: String,
        date: String
    ): TargetSelectionEntity? =
        selectionDao.get(targetId, date)

    suspend fun getSelectedForDate(date: String): Set<String> =
        selectionDao.getSelectedForDate(date).toSet()

    fun observeSelectedForDate(date: String): Flow<List<String>> =
        selectionDao.observeSelectedForDate(date)

    suspend fun addTarget(name: String, days: Int, deadline: LocalDate?) {
        dao.insert(TargetEntity(name = name, days = days, deadline = deadline))
    }

    suspend fun deleteTarget(id: String) = dao.deleteById(id)

    suspend fun updateTarget(id: String, name: String, days: Int, deadline: LocalDate?) {
        dao.update(id, name, days, deadline)
    }

    suspend fun completeTarget(id: String) = dao.markCompleted(id)

    suspend fun extendTarget(id: String, additionalDays: Int) = dao.addDays(id, additionalDays)

    suspend fun getGoalReachedTargets(): List<TargetEntity> = dao.getGoalReachedTargets()

    fun observeCompleted(): Flow<List<TargetEntity>> = dao.observeCompleted()

    fun observeCompletedDaysForTarget(targetId: String): Flow<List<String>> =
        selectionDao.observeCompletedDaysForTarget(targetId)

    // Returns true if now selected, false if deselected
    suspend fun toggleSelection(targetId: String, date: String): Boolean {
        val inserted = selectionDao.insert(TargetSelectionEntity(targetId, date))
        return if (inserted >= 0L) {
            dao.incrementDaysSelected(targetId)
            true
        } else {
            selectionDao.delete(targetId, date)
            dao.decrementDaysSelected(targetId)
            false
        }
    }

    suspend fun applyRemote(target: TargetEntity) {
        dao.upsert(target)
    }

    suspend fun applyRemoteDelete(id: String) {
        dao.deleteLocal(id)
    }

    suspend fun applyRemoteSelection(selection: TargetSelectionEntity) {
        selectionDao.upsert(selection)
    }

    suspend fun applyRemoteSelectionDelete(
        targetId: String,
        date: String
    ) {
        selectionDao.deleteLocal(targetId, date)
    }
}
