package com.example.lifeinpoints.data.target

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TargetSelectionDao {
    @Query("SELECT targetId FROM target_selections WHERE date = :date")
    suspend fun getSelectedForDate(date: String): List<String>

    @Query("SELECT targetId FROM target_selections WHERE date = :date")
    fun observeSelectedForDate(date: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: TargetSelectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<TargetSelectionEntity>)

    @Upsert
    suspend fun upsert(selection: TargetSelectionEntity)

    @Query(" DELETE FROM target_selections WHERE targetId = :targetId AND date = :date")
    suspend fun deleteLocal(
        targetId: String,
        date: String
    )

    @Query("DELETE FROM target_selections WHERE targetId = :targetId AND date = :date")
    suspend fun delete(targetId: String, date: String)

    @Query("DELETE FROM target_selections")
    suspend fun deleteAll()

    @Query("DELETE FROM target_selections WHERE targetId IN (:targetIds)")
    suspend fun deleteByTargetIds(targetIds: List<String>)

    @Query("SELECT date FROM target_selections WHERE targetId = :targetId ORDER BY date DESC")
    fun observeCompletedDaysForTarget(targetId: String): Flow<List<String>>


    @Query("""
    SELECT * FROM target_selections
    WHERE targetId = :targetId AND date = :date
    LIMIT 1
    """)
    suspend fun get(
        targetId: String,
        date: String
    ): TargetSelectionEntity?

    @Query("""
    UPDATE target_selections
    SET isDeleted = 1,
        updatedAt = :updatedAt
    WHERE targetId = :targetId
      AND date = :date
    """)
    suspend fun markDeleted(
        targetId: String,
        date: String,
        updatedAt: Long
    )
}
