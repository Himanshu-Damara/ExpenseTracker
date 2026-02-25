package com.himanshu.expensetracker.domain.usecase.transaction

import com.himanshu.expensetracker.domain.model.Transaction
import com.himanshu.expensetracker.domain.model.CategoryTotal
import com.himanshu.expensetracker.domain.model.BankTotal
import com.himanshu.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction): Long =
        repository.addTransaction(transaction)
}

class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(): Flow<List<Transaction>> =
        repository.getAllTransactions()

    operator fun invoke(startMs: Long, endMs: Long): Flow<List<Transaction>> =
        repository.getTransactionsByRange(startMs, endMs)
}

class GetCategoryTotalsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(): Flow<List<CategoryTotal>> =
        repository.getCategoryTotals()
}

class GetBankTotalsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(): Flow<List<BankTotal>> =
        repository.getBankTotals()
}
