package com.example.lifeinpoints.data.level

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LevelProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: LevelProgressEntity)

    @Update
    suspend fun update(progress: LevelProgressEntity)

    @Query("SELECT * FROM level_progress WHERE id = '00000000-0000-0000-0000-000000000001'")
    suspend fun get(): LevelProgressEntity?

    @Query("SELECT * FROM level_progress WHERE id = '00000000-0000-0000-0000-000000000001'")
    fun observe(): Flow<LevelProgressEntity?>

    @Query("DELETE FROM level_progress")
    suspend fun clear()
}
