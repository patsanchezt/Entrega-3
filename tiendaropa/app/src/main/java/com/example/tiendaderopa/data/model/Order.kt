package com.example.tiendaderopa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userRut: String,
    val totalAmount: Double,
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
)
