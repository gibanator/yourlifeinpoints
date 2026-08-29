package com.example.lifeinpoints.data.dailyCategoryProgress


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.lifeinpoints.data.category.CategoryEntity

@Entity(
    tableName = "daily_category_progress",
    primaryKeys = ["date", "categoryId"],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["categoryId"])
    ]
)
data class DailyCategoryProgressEntity(
    val categoryId: String,

    val date: String,

    val value: Boolean,

    val comment: String?
)
