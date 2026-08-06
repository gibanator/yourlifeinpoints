package com.example.lifeinpoints.data.target

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TargetDao {
    @Query("SELECT * FROM targets WHERE isDeleted = 0 ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<TargetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(target: TargetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(targets: List<TargetEntity>)

    @Query("SELECT * FROM targets")
    suspend fun getAllLocal(): List<TargetEntity>

    @Query("UPDATE targets SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun deleteById(id: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE targets SET daysSelected = daysSelected + 1 WHERE id = :id")
    suspend fun incrementDaysSelected(id: Int)

    @Query("UPDATE targets SET daysSelected = MAX(0, daysSelected - 1) WHERE id = :id")
    suspend fun decrementDaysSelected(id: Int)

    @Query("UPDATE targets SET name = :name, days = :days, deadlineMillis = :deadlineMillis, updatedAt = :updatedAt WHERE id = :id")
    suspend fun update(id: Int, name: String, days: Int, deadlineMillis: Long?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE targets SET isCompleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun markCompleted(id: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE targets SET days = days + :additional, updatedAt = :updatedAt WHERE id = :id")
    suspend fun addDays(id: Int, additional: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM targets WHERE daysSelected >= days AND isCompleted = 0 AND isDeleted = 0")
    suspend fun getGoalReachedTargets(): List<TargetEntity>

    @Query("SELECT * FROM targets WHERE isCompleted = 1 AND isDeleted = 0 ORDER BY createdAt ASC")
    fun observeCompleted(): Flow<List<TargetEntity>>

    @Query("UPDATE targets SET isDeleted = 1 WHERE serverId IS NOT NULL AND serverId NOT IN (:serverIds)")
    suspend fun markServerBackedDeletedNotIn(serverIds: List<Long>)

    @Query("UPDATE targets SET isDeleted = 1 WHERE serverId IS NOT NULL")
    suspend fun markAllServerBackedDeleted()
}
