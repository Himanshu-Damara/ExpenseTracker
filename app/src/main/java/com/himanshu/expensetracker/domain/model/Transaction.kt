package com.himanshu.expensetracker.domain.model

data class Transaction(
    val id: Int = 0,
    val amount: Double,
    val category: String,
    val bank: String,
    val upiId: String,
    val payeeName: String,
    val status: String,
    val transactionId: String?,
    val transactionRef: String?,
    val timestamp: Long = System.currentTimeMillis()
)
