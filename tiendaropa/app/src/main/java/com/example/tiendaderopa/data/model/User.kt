package com.example.tiendaderopa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val rut: String,
    val username: String,
    val password: String,
    val isManager: Boolean = false
)
