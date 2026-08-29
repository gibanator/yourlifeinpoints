package com.example.lifeinpoints.data.target

import androidx.room.Entity

@Entity(tableName = "target_selections", primaryKeys = ["targetId", "date"])
data class TargetSelectionEntity(
    val targetId: String,
    val date: String,
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
