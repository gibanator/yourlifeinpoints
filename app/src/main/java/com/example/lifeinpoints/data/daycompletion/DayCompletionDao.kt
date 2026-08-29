// com.example.lifeinpoints.data.daycompletion/DayCompletionDao.kt
package com.example.lifeinpoints.data.daycompletion

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DayCompletionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dayCompletion: DayCompletionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dayCompletions: List<DayCompletionEntity>)

    @Upsert
    suspend fun upsert(dayCompletion: DayCompletionEntity)

    @Query("""
    UPDATE day_completion
    SET isDeleted = 1,
        updatedAt = :updatedAt
    WHERE date = :date
    """)
    suspend fun markDeleted(
        date: String,
        updatedAt: Long
    )

    @Query("SELECT * FROM day_completion WHERE date = :date")
    suspend fun getByDate(date: String): DayCompletionEntity?

    @Query("SELECT * FROM day_completion WHERE date = :date")
    fun observeByDate(date: String): Flow<DayCompletionEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM day_completion WHERE date = :date)")
    suspend fun exists(date: String): Boolean

    @Query("DELETE FROM day_completion WHERE date = :date")
    suspend fun deleteLocal(date: String)

    @Query("DELETE FROM day_completion")
    suspend fun deleteAll()

    @Query("SELECT * FROM day_completion ORDER BY date DESC")
    fun observeAllCompletedDays(): Flow<List<DayCompletionEntity>>

    @Query("SELECT * FROM day_completion WHERE date BETWEEN :fromDate AND :toDate")
    fun observeRange(fromDate: String, toDate: String): Flow<List<DayCompletionEntity>>
}
