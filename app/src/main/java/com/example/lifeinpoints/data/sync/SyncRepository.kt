package com.example.lifeinpoints.data.sync

import androidx.room.withTransaction
import com.example.lifeinpoints.data.AppDatabase
import com.example.lifeinpoints.data.category.CategoryEntity
import com.example.lifeinpoints.data.category.CategoryRepositoryNew
import com.example.lifeinpoints.data.dailyCategoryProgress.DailyCategoryProgressEntity
import com.example.lifeinpoints.data.dailyCategoryProgress.DailyCategoryProgressRepositoryNew
import com.example.lifeinpoints.data.daycompletion.DayCompletionEntity
import com.example.lifeinpoints.data.daycompletion.DayCompletionRepository
import com.example.lifeinpoints.data.pending.PendingSyncRepository
import com.example.lifeinpoints.data.pending.SyncEntityType
import com.example.lifeinpoints.data.remote.api.SyncApi
import com.example.lifeinpoints.data.remote.auth.AuthTokenProvider
import com.example.lifeinpoints.data.target.TargetEntity
import com.example.lifeinpoints.data.target.TargetRepository
import com.example.lifeinpoints.data.target.TargetSelectionEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import javax.inject.Inject

class SyncRepository @Inject constructor(
    private val database: AppDatabase,
    private val syncApi: SyncApi,
    private val authTokenProvider: AuthTokenProvider,
    private val syncPreferences: SyncPreferences,
    private val categoryRepository: CategoryRepositoryNew,
    private val dailyCategoryProgressRepository: DailyCategoryProgressRepositoryNew,
    private val dayCompletionRepository: DayCompletionRepository,
    private val targetRepository: TargetRepository,
    private val pendingSyncRepository: PendingSyncRepository,
) {
    private val syncMutex = Mutex()
    suspend fun pullInternal() {
        val auth = authTokenProvider.getAuthorizationHeader()
        val lastSyncTime = syncPreferences.getLastSyncTime()

        val response = syncApi.pull(
            authorization = auth,
            since = lastSyncTime
        )

        database.withTransaction {
            applyCategories(response.categories)
            applyDailyProgress(response.dailyProgress)
            applyDayCompletions(response.dayCompletions)
            applyTargets(response.targets)
            applyTargetSelections(response.targetSelections)
        }

        syncPreferences.setLastSyncTime(response.serverTime)
    }

    suspend fun pushInternal() {
        val pending = pendingSyncRepository.getAll()

        if (pending.isEmpty()) return

        val auth = authTokenProvider.getAuthorizationHeader()

        val categories = mutableListOf<SyncCategoryMutationDto>()
        val dailyProgress = mutableListOf<SyncDailyProgressMutationDto>()
        val dayCompletions = mutableListOf<SyncDayCompletionMutationDto>()
        val targets = mutableListOf<SyncTargetMutationDto>()
        val targetSelections = mutableListOf<SyncTargetSelectionMutationDto>()

        pending.forEach { item ->
            when (item.entityType) {

                SyncEntityType.CATEGORY -> {
                    val id = requireNotNull(item.entityId) {
                        "Pending CATEGORY ${item.id} has no entityId"
                    }

                    val entity = requireNotNull(categoryRepository.getById(id)) {
                        "Pending CATEGORY $id does not exist locally"
                    }

                    categories += SyncCategoryMutationDto(
                        id = entity.id,
                        name = entity.name,
                        nameKey = null,
                        sortOrder = entity.sortOrder,
                        active = entity.isActive,
                        system = entity.isSystem,
                        visible = entity.isVisible,
                        deleted = entity.isDeleted
                    )
                }

                SyncEntityType.DAILY_PROGRESS -> {
                    val date = requireNotNull(item.syncKey) {
                        "Pending DAILY_PROGRESS ${item.id} has no syncKey"
                    }

                    dailyCategoryProgressRepository
                        .getByDate(date)
                        .forEach { entity ->
                            dailyProgress += SyncDailyProgressMutationDto(
                                date = entity.date,
                                categoryId = entity.categoryId,
                                completed = entity.value,
                                comment = entity.comment
                            )
                        }
                }

                SyncEntityType.DAY_COMPLETION -> {
                    val date = requireNotNull(item.syncKey) {
                        "Pending DAY_COMPLETION ${item.id} has no syncKey"
                    }

                    val entity = requireNotNull(
                        dayCompletionRepository.getCompletedEntity(date)
                    ) {
                        "Pending DAY_COMPLETION $date does not exist locally"
                    }

                    dayCompletions += SyncDayCompletionMutationDto(
                        date = entity.date,
                        deleted = entity.isDeleted
                    )
                }

                SyncEntityType.TARGET -> {
                    val id = requireNotNull(item.entityId) {
                        "Pending TARGET ${item.id} has no entityId"
                    }

                    val entity = requireNotNull(targetRepository.getById(id)) {
                        "Pending TARGET $id does not exist locally"
                    }

                    targets += SyncTargetMutationDto(
                        id = entity.id,
                        name = entity.name,
                        days = entity.days,
                        daysSelected = entity.daysSelected,
                        completed = entity.isCompleted,
                        deadline = entity.deadline?.toString(),
                        deleted = entity.isDeleted
                    )
                }

                SyncEntityType.TARGET_SELECTION -> {
                    val key = requireNotNull(item.syncKey) {
                        "Pending TARGET_SELECTION ${item.id} has no syncKey"
                    }

                    val parts = key.split("|", limit = 2)

                    require(parts.size == 2) {
                        "Invalid TARGET_SELECTION syncKey: $key"
                    }

                    val targetId = parts[0]
                    val date = parts[1]

                    val entity = requireNotNull(
                        targetRepository.getSelection(targetId, date)
                    ) {
                        "Pending TARGET_SELECTION $key does not exist locally"
                    }

                    targetSelections += SyncTargetSelectionMutationDto(
                        targetId = entity.targetId,
                        date = entity.date,
                        deleted = entity.isDeleted
                    )
                }
            }
        }

        syncApi.push(
            authorization = auth,
            request = SyncPushRequestDto(
                categories = categories,
                dailyProgress = dailyProgress,
                dayCompletions = dayCompletions,
                targets = targets,
                targetSelections = targetSelections
            )
        )

        pendingSyncRepository.remove(
            pending.map { it.id }
        )
    }

    suspend fun sync() = syncMutex.withLock {
        pushInternal()
        pullInternal()
    }

    suspend fun pull() = syncMutex.withLock {
        pullInternal()
    }

    suspend fun push() = syncMutex.withLock {
        pushInternal()
    }

    private suspend fun applyCategories(
        categories: List<SyncCategoryDto>
    ) {
        categories.forEach { dto ->
            if (dto.deleted) {
                categoryRepository.applyRemoteDelete(dto.id)
            } else {
                categoryRepository.applyRemote(
                    CategoryEntity(
                        id = dto.id,
                        name = dto.name,
                        sortOrder = dto.sortOrder,
                        isActive = dto.active,
                        isSystem = dto.system,
                        isVisible = dto.visible,
                        createdAt = dto.createdAt.toMillis(),
                        updatedAt = dto.updatedAt.toMillis()
                    )
                )
            }
        }
    }

    private suspend fun applyDailyProgress(
        progress: List<SyncDailyProgressDto>
    ) {
        progress.forEach { dto ->
            dailyCategoryProgressRepository.applyRemote(
                DailyCategoryProgressEntity(
                    date = dto.date,
                    categoryId = dto.categoryId,
                    value = dto.completed,
                    comment = dto.comment
                )
            )
        }
    }

    private suspend fun applyDayCompletions(
        completions: List<SyncDayCompletionDto>
    ) {
        completions.forEach { dto ->
            if (dto.deleted) {
                dayCompletionRepository.applyRemoteDelete(dto.date)
            } else {
                dayCompletionRepository.applyRemote(
                    DayCompletionEntity(
                        date = dto.date
                    )
                )
            }
        }
    }

    private suspend fun applyTargets(
        targets: List<SyncTargetDto>
    ) {
        targets.forEach { dto ->
            if (dto.deleted) {
                targetRepository.applyRemoteDelete(dto.id)
            } else {
                targetRepository.applyRemote(
                    TargetEntity(
                        id = dto.id,
                        name = dto.name,
                        days = dto.days,
                        daysSelected = dto.daysSelected,
                        isCompleted = dto.completed,
                        deadline = dto.deadline,
                        createdAt = dto.createdAt.toMillis(),
                        updatedAt = dto.updatedAt.toMillis()
                    )
                )
            }
        }
    }


    private suspend fun applyTargetSelections(
        selections: List<SyncTargetSelectionDto>
    ) {
        selections.forEach { dto ->
            if (dto.deleted) {
                targetRepository.applyRemoteSelectionDelete(
                    targetId = dto.targetId,
                        date = dto.date
                    )
                } else {
                    targetRepository.applyRemoteSelection(
                        TargetSelectionEntity(
                            targetId = dto.targetId,
                            date = dto.date
                        )
                    )
                }
            }
        }

    private fun String.toMillis(): Long =
        Instant.parse(this).toEpochMilli()
}
