package com.example.lifeinpoints.data.sync

import java.time.LocalDate

data class SyncResponseDto(
    val categories: List<SyncCategoryDto> = emptyList(),
    val dailyProgress: List<SyncDailyProgressDto> = emptyList(),
    val dayCompletions: List<SyncDayCompletionDto> = emptyList(),
    val commentTemplates: List<SyncCommentTemplateDto> = emptyList(),
    val targets: List<SyncTargetDto> = emptyList(),
    val targetSelections: List<SyncTargetSelectionDto> = emptyList(),
    val serverTime: String
)

data class SyncCategoryDto(
    val id: String,
    val name: String,
    val nameKey: String?,
    val sortOrder: Int,
    val active: Boolean,
    val system: Boolean,
    val visible: Boolean,
    val deleted: Boolean,
    val createdAt: String,
    val updatedAt: String
)

data class SyncDailyProgressDto(
    val date: String,
    val categoryId: String,
    val completed: Boolean,
    val comment: String?,
    val updatedAt: String
)

data class SyncDayCompletionDto(
    val date: String,
    val deleted: Boolean,
    val updatedAt: String
)

data class SyncCommentTemplateDto(
    val id: String,
    val categoryId: String,
    val position: Int,
    val text: String
)

data class SyncTargetDto(
    val id: String,
    val name: String,
    val days: Int,
    val daysSelected: Int,
    val completed: Boolean,
    val deadline: LocalDate?,
    val deleted: Boolean,
    val createdAt: String,
    val updatedAt: String
)

data class SyncTargetSelectionDto(
    val targetId: String,
    val date: String,
    val deleted: Boolean,
    val updatedAt: String
)