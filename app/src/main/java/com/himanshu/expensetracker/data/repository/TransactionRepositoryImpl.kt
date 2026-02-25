package com.himanshu.expensetracker.data.repository

import com.himanshu.expensetracker.data.local.dao.TransactionDao
import com.himanshu.expensetracker.data.local.dao.CategoryTotal
import com.himanshu.expensetracker.data.local.dao.BankTotal
import com.himanshu.expensetracker.data.local.entity.TransactionEntity
import com.himanshu.expensetracker.domain.model.Transaction
import com.himanshu.expensetracker.domain.model.CategoryTotal as DomainCategoryTotal
import com.himanshu.expensetracker.domain.model.BankTotal as DomainBankTotal
import com.himanshu.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> =
        dao.getAllTransactions().map { list -> list.map { it.toDomain() } }

    override fun getTransactionsByRange(startMs: Long, endMs: Long): Flow<List<Transaction>> =
        dao.getTransactionsByRange(startMs, endMs).map { list -> list.map { it.toDomain() } }

    override fun getCategoryTotals(): Flow<List<DomainCategoryTotal>> =
        dao.getCategoryTotals().map { list ->
            list.map { DomainCategoryTotal(it.category, it.total) }
        }

    override fun getBankTotals(): Flow<List<DomainBankTotal>> =
        dao.getBankTotals().map { list ->
            list.map { DomainBankTotal(it.bank, it.total) }
        }

    override suspend fun getTotalSpentInRange(startMs: Long, endMs: Long): Double =
        dao.getTotalSpentInRange(startMs, endMs) ?: 0.0

    override suspend fun addTransaction(transaction: Transaction): Long =
        dao.insertTransaction(transaction.toEntity())

    override suspend fun deleteTransaction(transaction: Transaction) =
        dao.deleteTransaction(transaction.toEntity())

    // Mapping extensions
    private fun TransactionEntity.toDomain() = Transaction(
        id = id,
        amount = amount,
        category = category,
        bank = bank,
        upiId = upiId,
        payeeName = payeeName,
        status = status,
        transactionId = transactionId,
        transactionRef = transactionRef,
        timestamp = timestamp
    )

    private fun Transaction.toEntity() = TransactionEntity(
        id = id,
        amount = amount,
        category = category,
        bank = bank,
        upiId = upiId,
        payeeName = payeeName,
        status = status,
        transactionId = transactionId,
        transactionRef = transactionRef,
        timestamp = timestamp
    )
}
