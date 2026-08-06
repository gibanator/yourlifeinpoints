package com.example.lifeinpoints.data.remote.sync

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class SyncSnapshotDto(
    val categories: List<SyncCategoryDto>? = emptyList(),
    val dailyProgress: List<SyncDailyProgressDto>? = emptyList(),
    val dayCompletions: List<SyncDayCompletionDto>? = emptyList(),
    val commentTemplates: List<SyncCommentTemplateDto>? = emptyList(),
    val targets: List<SyncTargetDto>? = emptyList(),
    val targetSelections: List<SyncTargetSelectionDto>? = emptyList()
)

data class SyncCategoryDto(
    @SerializedName(value = "id", alternate = ["categoryId", "category_id"])
    val id: Long,
    val name: String,
    @SerializedName(value = "active", alternate = ["isActive", "is_active"])
    val active: Boolean = true,
    @SerializedName(value = "visible", alternate = ["isVisible", "is_visible"])
    val visible: Boolean = true,
    val createdAt: JsonElement? = null,
    val updatedAt: JsonElement? = null,
    @SerializedName(value = "deleted", alternate = ["isDeleted", "is_deleted"])
    val deleted: Boolean = false
)

data class SyncDailyProgressDto(
    val date: String,
    val items: List<SyncProgressItemDto>? = emptyList()
)

data class SyncProgressItemDto(
    @SerializedName(value = "categoryId", alternate = ["category_id"])
    val categoryId: Long,
    val completed: Boolean,
    val comment: String? = null
)

data class SyncDayCompletionDto(
    val date: String,
    val xpEarned: Int = 0
)

data class SyncCommentTemplateDto(
    val id: Long,
    @SerializedName(value = "categoryId", alternate = ["category_id"])
    val categoryId: Long,
    val position: Int,
    val text: String
)

data class SyncTargetDto(
    val id: Long,
    val name: String,
    val days: Int,
    val daysSelected: Int = 0,
    @SerializedName(value = "completed", alternate = ["isCompleted", "is_completed"])
    val completed: Boolean = false,
    val deadlineMillis: JsonElement? = null,
    val createdAt: JsonElement? = null,
    val updatedAt: JsonElement? = null,
    @SerializedName(value = "deleted", alternate = ["isDeleted", "is_deleted"])
    val deleted: Boolean = false
)

data class SyncTargetSelectionDto(
    @SerializedName(value = "targetId", alternate = ["target_id"])
    val targetId: Long,
    val date: String
)
