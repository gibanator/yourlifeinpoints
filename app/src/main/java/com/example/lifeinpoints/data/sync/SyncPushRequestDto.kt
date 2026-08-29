package com.example.lifeinpoints.data.sync

data class SyncPushRequestDto(
    val categories: List<SyncCategoryMutationDto> = emptyList(),
    val dailyProgress: List<SyncDailyProgressMutationDto> = emptyList(),
    val dayCompletions: List<SyncDayCompletionMutationDto> = emptyList(),
    val targets: List<SyncTargetMutationDto> = emptyList(),
    val targetSelections: List<SyncTargetSelectionMutationDto> = emptyList()
)

data class SyncCategoryMutationDto(
    val id: String,
    val name: String,
    val nameKey: String?,
    val sortOrder: Int,
    val active: Boolean,
    val system: Boolean,
    val visible: Boolean,
    val deleted: Boolean
)

data class SyncDailyProgressMutationDto(
    val date: String,
    val categoryId: String,
    val completed: Boolean,
    val comment: String?
)

data class SyncDayCompletionMutationDto(
    val date: String,
    val deleted: Boolean
)

data class SyncTargetMutationDto(
    val id: String,
    val name: String,
    val days: Int,
    val daysSelected: Int,
    val completed: Boolean,
    val deadline: String?,
    val deleted: Boolean
)

data class SyncTargetSelectionMutationDto(
    val targetId: String,
    val date: String,
    val deleted: Boolean
)