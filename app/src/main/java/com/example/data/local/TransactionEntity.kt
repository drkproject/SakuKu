package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["date"]),
        Index(value = ["category"])
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val id: Long,
    val amount: Long,
    val category: String,
    val note: String,
    val location: String,
    val method: String,
    val date: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
