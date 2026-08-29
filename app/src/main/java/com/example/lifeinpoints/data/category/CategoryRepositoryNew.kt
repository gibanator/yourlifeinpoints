package com.example.lifeinpoints.data.category

import android.content.Context
import androidx.room.withTransaction
import com.example.lifeinpoints.R
import com.example.lifeinpoints.data.AppDatabase
import com.example.lifeinpoints.data.pending.PendingSyncRepository
import com.example.lifeinpoints.data.pending.SyncEntityType
import com.example.lifeinpoints.data.sync.SyncScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryNew @Inject constructor(
    private val database: AppDatabase,
    private val categoryDao: CategoryDao,
    private val pendingSyncRepository: PendingSyncRepository,
    private val syncScheduler: SyncScheduler,
    @ApplicationContext private val context: Context
) {
    fun observeAll() = categoryDao.observeAll()

    fun observeVisibleCategories() = categoryDao.observeVisibleCategories()
    fun observeVisibleCategoriesCreatedBefore(
        fromTime: Long
    ): Flow<List<CategoryEntity>> =
        categoryDao.observeVisibleCategoriesCreatedBefore(fromTime)


    suspend fun initializeSystemCategories() {
        // Пока можно оставить пустым, если системные категории создаются локально/seed-ом.
    }

    suspend fun addCategory(
        name: String,
        createdAt: Long = System.currentTimeMillis()
    ) {
        val trimmedName = name.trim()
        require(trimmedName.isNotBlank()) { "Category name cannot be blank" }

        database.withTransaction {
            require(!categoryDao.existsByName(trimmedName)) {
                context.getString(R.string.error_category_already_exists)
            }

            val category = CategoryEntity(
                name = trimmedName,
                createdAt = createdAt,
                updatedAt = System.currentTimeMillis(),
                isActive = true,
                isVisible = true,
                isSystem = false
            )
            categoryDao.insert(category)

            pendingSyncRepository.enqueueEntity(
                type = SyncEntityType.CATEGORY,
                entityId = category.id
            )
        }

        syncScheduler.enqueueSync()
    }

    /**
     * Массово добавляет категории (например, стартовый шаблон из онбординга)
     * одной транзакцией и с одним запуском синхронизации.
     * Пустые имена и дубликаты внутри списка отбрасываются.
     */
    suspend fun addCategories(
        names: List<String>,
        createdAt: Long = System.currentTimeMillis()
    ) {
        val trimmedNames = names
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }

        if (trimmedNames.isEmpty()) return

        database.withTransaction {
            trimmedNames
                .filterNot { name -> categoryDao.existsByName(name) }
                .forEachIndexed { index, name ->
                    val category = CategoryEntity(
                        name = name,
                        sortOrder = index,
                        createdAt = createdAt,
                        updatedAt = System.currentTimeMillis(),
                        isActive = true,
                        isVisible = true,
                        isSystem = false
                    )
                    categoryDao.insert(category)

                    pendingSyncRepository.enqueueEntity(
                        type = SyncEntityType.CATEGORY,
                        entityId = category.id
                    )
                }
        }

        syncScheduler.enqueueSync()
    }

    suspend fun updateCategory(
        categoryId: String,
        name: String,
        active: Boolean,
        visible: Boolean
    ) {
        val trimmedName = name.trim()
        require(trimmedName.isNotBlank()) { "Category name cannot be blank" }

        database.withTransaction {
            categoryDao.updateCategoryFields(
                id = categoryId,
                name = trimmedName,
                active = active,
                visible = visible,
                updatedAt = System.currentTimeMillis()
            )

            pendingSyncRepository.enqueueEntity(
                type = SyncEntityType.CATEGORY,
                entityId = categoryId
            )
        }

        syncScheduler.enqueueSync()
    }

    suspend fun deleteCategory(categoryId: String) {
        database.withTransaction {
            categoryDao.markDeleted(
                id = categoryId,
                updatedAt = System.currentTimeMillis()
            )

            pendingSyncRepository.enqueueEntity(
                type = SyncEntityType.CATEGORY,
                entityId = categoryId
            )
        }

        syncScheduler.enqueueSync()
    }

    suspend fun setCategoryVisibility(categoryId: String, visible: Boolean) {
        database.withTransaction {
            categoryDao.setVisibility(
                id = categoryId,
                isVisible = visible,
                updatedAt = System.currentTimeMillis()
            )

            pendingSyncRepository.enqueueEntity(
                type = SyncEntityType.CATEGORY,
                entityId = categoryId
            )
        }

        syncScheduler.enqueueSync()
    }

    suspend fun applyRemote(category: CategoryEntity) {
        categoryDao.upsert(category)
    }

    suspend fun applyRemoteDelete(categoryId: String) {
        categoryDao.deleteLocal(categoryId)
    }

    suspend fun getById(id: String): CategoryEntity? {
        return categoryDao.getById(id)
    }


//    suspend fun getVisibleCategoriesCreatedBefore(fromTime: Long): List<CategoryEntity> {
//        return categoryDao.getVisibleCategoriesCreatedBefore(fromTime)
//    }

}
