package com.example.lifeinpoints.data.categoryTemplate

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow


@Dao
interface CommentTemplateDao {

    // --- Read ---

    @Query("""
    SELECT * FROM comment_templates
    ORDER BY categoryId ASC, position ASC
    """
    )
    fun observeAll(): Flow<List<CommentTemplateEntity>>

    @Query("SELECT * FROM comment_templates")
    suspend fun getAllLocal(): List<CommentTemplateEntity>

    @Query(
        """
        SELECT * FROM comment_templates
        WHERE categoryId = :categoryId
        ORDER BY position ASC
    """
    )
    fun observeByCategory(categoryId: String): Flow<List<CommentTemplateEntity>>

    @Query(
        """
        SELECT * FROM comment_templates
        WHERE categoryId = :categoryId
        ORDER BY position ASC
    """
    )
    suspend fun getByCategory(categoryId: String): List<CommentTemplateEntity>

    @Query(
        """
        SELECT * FROM comment_templates
        WHERE categoryId = :categoryId AND position = :position
        LIMIT 1
    """
    )
    suspend fun getSlot(categoryId: String, position: Int): CommentTemplateEntity?

    // --- Write ---

    @Upsert
    suspend fun upsert(template: CommentTemplateEntity)

    @Upsert
    suspend fun upsertAll(templates: List<CommentTemplateEntity>)

    @Query(
        """
        DELETE FROM comment_templates
        WHERE categoryId = :categoryId AND position = :position
    """
    )
    suspend fun clearSlot(categoryId: String, position: Int)

    @Query(
        """
        DELETE FROM comment_templates
        WHERE categoryId = :categoryId
    """
    )
    suspend fun deleteByCategory(categoryId: String)

    @Query("DELETE FROM comment_templates WHERE id NOT IN (:ids)")
    suspend fun deleteNotIn(ids: List<String>)

    @Query("DELETE FROM comment_templates")
    suspend fun deleteAll()

    // --- Optional: for "reorder" support later ---

    @Transaction
    suspend fun replaceAllForCategory(categoryId: String, newTemplates: List<CommentTemplateEntity>) {
        deleteByCategory(categoryId)
        upsertAll(newTemplates)
    }
}
