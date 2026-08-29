package com.example.lifeinpoints.data.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val username: String,

    val email: String,

    val createdAt: Long = System.currentTimeMillis() // timestamp
)
