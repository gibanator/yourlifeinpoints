package com.example.lifeinpoints.data.category

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Upsert
    suspend fun upsert(category: CategoryEntity)

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: String): CategoryEntity?

    @Query("SELECT * FROM categories")
    suspend fun getAllLocal(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<CategoryEntity>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM categories
            WHERE isDeleted = 0 AND name = :name COLLATE NOCASE
        )
    """)
    suspend fun existsByName(name: String): Boolean

    @Query("""
        SELECT * FROM categories 
        WHERE isDeleted = 0 
        ORDER BY isSystem ASC, sortOrder DESC
    """)
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("""
        SELECT * FROM categories 
        WHERE isVisible = 1 AND isDeleted = 0 
        ORDER BY isSystem ASC, sortOrder DESC
    """)
    fun observeVisibleCategories(): Flow<List<CategoryEntity>>

    @Query("""
    SELECT *
    FROM categories
    WHERE isVisible = 1
      AND isDeleted = 0
      AND createdAt <= :fromTime
    ORDER BY isSystem ASC, sortOrder DESC
    """)
    fun observeVisibleCategoriesCreatedBefore(
        fromTime: Long
    ): Flow<List<CategoryEntity>>

    @Query("""
        UPDATE categories 
        SET name = :name, updatedAt = :updatedAt 
        WHERE id = :id
    """)
    suspend fun updateName(
        id: String,
        name: String,
        updatedAt: Long = System.currentTimeMillis()
    )



    @Query("""
    UPDATE categories
    SET isVisible = :isVisible,
        updatedAt = :updatedAt
    WHERE id = :id
    """)
    suspend fun setVisibility(
        id: String,
        isVisible: Boolean,
        updatedAt: Long
    )

    @Query("""
        UPDATE categories 
        SET isDeleted = 1, isActive = 0, updatedAt = :updatedAt 
        WHERE id = :id
    """)
    suspend fun markDeleted(
        id: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("""
    UPDATE categories
    SET name = :name,
        isActive = :active,
        isVisible = :visible,
        updatedAt = :updatedAt
    WHERE id = :id
    """)
    suspend fun updateCategoryFields(
        id: String,
        name: String,
        active: Boolean,
        visible: Boolean,
        updatedAt: Long
    )

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteLocal(id: String)
}
