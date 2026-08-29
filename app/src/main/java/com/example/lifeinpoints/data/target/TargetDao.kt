package com.example.lifeinpoints.data.target

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface TargetDao {
    @Query("SELECT * FROM targets WHERE isDeleted = 0 ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<TargetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(target: TargetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(targets: List<TargetEntity>)

    @Upsert
    suspend fun upsert(target: TargetEntity)

    @Query("SELECT * FROM targets WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TargetEntity?

    @Query("SELECT * FROM targets")
    suspend fun getAllLocal(): List<TargetEntity>

    @Query("UPDATE targets SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun deleteById(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE targets SET daysSelected = daysSelected + 1 WHERE id = :id")
    suspend fun incrementDaysSelected(id: String)

    @Query("UPDATE targets SET daysSelected = MAX(0, daysSelected - 1) WHERE id = :id")
    suspend fun decrementDaysSelected(id: String)

    @Query("UPDATE targets SET name = :name, days = :days, deadline = :deadline, updatedAt = :updatedAt WHERE id = :id")
    suspend fun update(id: String, name: String, days: Int, deadline: LocalDate?, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE targets SET isCompleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun markCompleted(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE targets SET days = days + :additional, updatedAt = :updatedAt WHERE id = :id")
    suspend fun addDays(id: String, additional: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM targets WHERE daysSelected >= days AND isCompleted = 0 AND isDeleted = 0")
    suspend fun getGoalReachedTargets(): List<TargetEntity>

    @Query("SELECT * FROM targets WHERE isCompleted = 1 AND isDeleted = 0 ORDER BY createdAt ASC")
    fun observeCompleted(): Flow<List<TargetEntity>>

    @Query("UPDATE targets SET isDeleted = 1 WHERE id NOT IN (:ids)")
    suspend fun markDeletedNotIn(ids: List<String>)

    @Query("UPDATE targets SET isDeleted = 1")
    suspend fun markAllDeleted()

    @Query("DELETE FROM targets WHERE id = :id")
    suspend fun deleteLocal(id: String)

}
