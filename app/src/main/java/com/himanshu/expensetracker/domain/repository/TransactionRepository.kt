package com.himanshu.expensetracker.domain.repository

import com.himanshu.expensetracker.domain.model.Transaction
import com.himanshu.expensetracker.domain.model.CategoryTotal
import com.himanshu.expensetracker.domain.model.BankTotal
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getTransactionsByRange(startMs: Long, endMs: Long): Flow<List<Transaction>>
    fun getCategoryTotals(): Flow<List<CategoryTotal>>
    fun getBankTotals(): Flow<List<BankTotal>>
    suspend fun getTotalSpentInRange(startMs: Long, endMs: Long): Double
    suspend fun addTransaction(transaction: Transaction): Long
    suspend fun deleteTransaction(transaction: Transaction)
}
