package com.himanshu.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val category: String,
    val bank: String,
    val upiId: String,
    val payeeName: String,
    val status: String,           // SUCCESS, FAILURE, PENDING
    val transactionId: String?,   // UPI transaction ID (if returned)
    val transactionRef: String?,  // UPI transaction reference
    val timestamp: Long = System.currentTimeMillis()
)
