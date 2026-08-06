package com.example.lifeinpoints.data.sync

import android.util.Log
import androidx.room.withTransaction
import com.example.lifeinpoints.data.AppDatabase
import com.example.lifeinpoints.data.category.CategoryDao
import com.example.lifeinpoints.data.category.CategoryEntity
import com.example.lifeinpoints.data.categoryTemplate.CommentTemplateDao
import com.example.lifeinpoints.data.categoryTemplate.CommentTemplateEntity
import com.example.lifeinpoints.data.dailyCategoryProgress.DailyCategoryProgressDao
import com.example.lifeinpoints.data.dailyCategoryProgress.DailyCategoryProgressEntity
import com.example.lifeinpoints.data.daycompletion.DayCompletionDao
import com.example.lifeinpoints.data.daycompletion.DayCompletionEntity
import com.example.lifeinpoints.data.remote.api.SyncApi
import com.example.lifeinpoints.data.remote.auth.AuthTokenProvider
import com.example.lifeinpoints.data.remote.sync.SyncSnapshotDto
import com.example.lifeinpoints.data.target.TargetDao
import com.example.lifeinpoints.data.target.TargetEntity
import com.example.lifeinpoints.data.target.TargetSelectionDao
import com.example.lifeinpoints.data.target.TargetSelectionEntity
import com.google.gson.JsonElement
import java.io.IOException
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackwardsSyncer @Inject constructor(
    private val database: AppDatabase,
    private val outboxSyncer: OutboxSyncer,
    private val syncApi: SyncApi,
    private val auth: AuthTokenProvider,
    private val categoryDao: CategoryDao,
    private val dailyProgressDao: DailyCategoryProgressDao,
    private val dayCompletionDao: DayCompletionDao,
    private val commentTemplateDao: CommentTemplateDao,
    private val targetDao: TargetDao,
    private val targetSelectionDao: TargetSelectionDao
) {
    suspend fun syncOnce() {
        if (!auth.isLoggedIn()) {
            return
        }

        // OutboxSyncer now handles its own internal exceptions
        outboxSyncer.syncOnce()

        try {
            val token = auth.getAuthorizationHeader()
            val snapshot = syncApi.getSnapshot(token)

            database.withTransaction {
                applySnapshot(snapshot)
            }
        } catch (e: IOException) {
            Log.e("BackwardsSyncer", "Network error during snapshot sync", e)
        } catch (e: Exception) {
            Log.e("BackwardsSyncer", "Unexpected error during snapshot sync", e)
        }
    }

    private suspend fun applySnapshot(snapshot: SyncSnapshotDto) {
        importCategories(snapshot)
        val categoryLocalIdByServerId = categoryDao.getAllLocal()
            .mapNotNull { category -> category.serverId?.let { it to category.localId } }
            .toMap()

        importTargets(snapshot)
        val targetLocalIdByServerId = targetDao.getAllLocal()
            .mapNotNull { target -> target.serverId?.let { it to target.id } }
            .toMap()

        importCommentTemplates(snapshot, categoryLocalIdByServerId)
        importDailyProgress(snapshot, categoryLocalIdByServerId)
        importDayCompletions(snapshot)
        importTargetSelections(snapshot, targetLocalIdByServerId)
    }

    private suspend fun importCategories(snapshot: SyncSnapshotDto) {
        val existingByServerId = categoryDao.getAllLocal()
            .mapNotNull { category -> category.serverId?.let { it to category } }
            .toMap()

        snapshot.categories.orEmpty().forEach { remote ->
            val existing = existingByServerId[remote.id]
            val entity = CategoryEntity(
                localId = existing?.localId ?: 0,
                serverId = remote.id,
                name = remote.name,
                sortOrder = existing?.sortOrder ?: 0,
                isActive = remote.active && !remote.deleted,
                createdAt = remote.createdAt.toEpochMillisOrNull() ?: existing?.createdAt ?: System.currentTimeMillis(),
                updatedAt = remote.updatedAt.toEpochMillisOrNull() ?: System.currentTimeMillis(),
                isSystem = existing?.isSystem ?: false,
                isVisible = remote.visible,
                isDeleted = remote.deleted
            )

            if (existing == null) {
                categoryDao.insert(entity)
            } else {
                categoryDao.update(entity)
            }
        }
    }

    private suspend fun importTargets(snapshot: SyncSnapshotDto) {
        val existingByServerId = targetDao.getAllLocal()
            .mapNotNull { target -> target.serverId?.let { it to target } }
            .toMap()

        snapshot.targets.orEmpty().forEach { remote ->
            val existing = existingByServerId[remote.id]
            val entity = TargetEntity(
                id = existing?.id ?: 0,
                serverId = remote.id,
                name = remote.name,
                days = remote.days,
                daysSelected = remote.daysSelected,
                isCompleted = remote.completed,
                deadlineMillis = remote.deadlineMillis.toEpochMillisOrNull(),
                createdAt = remote.createdAt.toEpochMillisOrNull() ?: existing?.createdAt ?: System.currentTimeMillis(),
                updatedAt = remote.updatedAt.toEpochMillisOrNull() ?: System.currentTimeMillis(),
                isDeleted = remote.deleted
            )

            if (existing == null) {
                targetDao.insert(entity)
            } else {
                targetDao.insert(entity)
            }
        }

        val serverIds = snapshot.targets.orEmpty().map { it.id }
        if (serverIds.isEmpty()) {
            targetDao.markAllServerBackedDeleted()
        } else {
            targetDao.markServerBackedDeletedNotIn(serverIds)
        }
    }

    private suspend fun importCommentTemplates(
        snapshot: SyncSnapshotDto,
        categoryLocalIdByServerId: Map<Long, Int>
    ) {
        val existingByServerId = commentTemplateDao.getAllLocal()
            .mapNotNull { template -> template.serverId?.let { it to template } }
            .toMap()

        val templates = snapshot.commentTemplates.orEmpty().mapNotNull { remote ->
            val categoryLocalId = categoryLocalIdByServerId[remote.categoryId] ?: return@mapNotNull null
            val existing = existingByServerId[remote.id]
            CommentTemplateEntity(
                id = existing?.id ?: 0,
                serverId = remote.id,
                categoryLocalId = categoryLocalId,
                position = remote.position,
                text = remote.text
            )
        }

        if (templates.isNotEmpty()) {
            commentTemplateDao.upsertAll(templates)
        }

        val serverIds = snapshot.commentTemplates.orEmpty().map { it.id }
        if (serverIds.isEmpty()) {
            commentTemplateDao.deleteAllServerBacked()
        } else {
            commentTemplateDao.deleteServerBackedNotIn(serverIds)
        }
    }

    private suspend fun importDailyProgress(
        snapshot: SyncSnapshotDto,
        categoryLocalIdByServerId: Map<Long, Int>
    ) {
        val serverBackedCategoryIds = categoryLocalIdByServerId.values.toList()
        val rows = snapshot.dailyProgress.orEmpty().flatMap { day ->
            day.items.orEmpty().mapNotNull { item ->
                val categoryLocalId = categoryLocalIdByServerId[item.categoryId] ?: return@mapNotNull null
                DailyCategoryProgressEntity(
                    categoryLocalId = categoryLocalId,
                    date = day.date,
                    value = item.completed,
                    comment = item.comment
                )
            }
        }

        if (serverBackedCategoryIds.isNotEmpty()) {
            dailyProgressDao.deleteByCategoryIds(serverBackedCategoryIds)
        }
        if (rows.isNotEmpty()) {
            dailyProgressDao.upsertAll(rows)
        }
    }

    private suspend fun importDayCompletions(snapshot: SyncSnapshotDto) {
        dayCompletionDao.deleteAll()
        val rows = snapshot.dayCompletions.orEmpty().map { remote ->
            DayCompletionEntity(
                date = remote.date,
                xpEarned = remote.xpEarned
            )
        }
        if (rows.isNotEmpty()) {
            dayCompletionDao.insertAll(rows)
        }
    }

    private suspend fun importTargetSelections(
        snapshot: SyncSnapshotDto,
        targetLocalIdByServerId: Map<Long, Int>
    ) {
        val serverBackedTargetIds = targetLocalIdByServerId.values.toList()
        if (serverBackedTargetIds.isNotEmpty()) {
            targetSelectionDao.deleteByTargetIds(serverBackedTargetIds)
        }
        val rows = snapshot.targetSelections.orEmpty().mapNotNull { remote ->
            val targetLocalId = targetLocalIdByServerId[remote.targetId] ?: return@mapNotNull null
            TargetSelectionEntity(
                targetId = targetLocalId,
                date = remote.date
            )
        }
        if (rows.isNotEmpty()) {
            targetSelectionDao.insertAll(rows)
        }
    }

}

private fun JsonElement?.toEpochMillisOrNull(): Long? {
    if (this == null || isJsonNull || !isJsonPrimitive) {
        return null
    }

    val primitive = asJsonPrimitive
    if (primitive.isNumber) {
        return runCatching { primitive.asLong }.getOrNull()
    }

    val value = runCatching { primitive.asString.trim() }.getOrNull().orEmpty()
    if (value.isBlank()) {
        return null
    }

    value.toLongOrNull()?.let { return it }
    runCatching { return Instant.parse(value).toEpochMilli() }
    runCatching { return OffsetDateTime.parse(value).toInstant().toEpochMilli() }
    runCatching {
        return LocalDateTime.parse(value)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    return null
}
