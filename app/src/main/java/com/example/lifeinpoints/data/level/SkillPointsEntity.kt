package com.example.lifeinpoints.data.level

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "skill_points")
data class SkillPointsEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val skillType: String, // "strength", "agility", etc.
    val points: Int = 0
)
