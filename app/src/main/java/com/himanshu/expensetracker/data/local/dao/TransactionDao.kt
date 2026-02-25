package com.himanshu.expensetracker.data.local.dao

import androidx.room.*
import com.himanshu.expensetracker.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

data class CategoryTotal(val category: String, val total: Double)
data class BankTotal(val bank: String, val total: Double)

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE timestamp BETWEEN :startMs AND :endMs 
        ORDER BY timestamp DESC
    """)
    fun getTransactionsByRange(startMs: Long, endMs: Long): Flow<List<TransactionEntity>>

    @Query("""
        SELECT category, SUM(amount) as total 
        FROM transactions 
        WHERE status = 'SUCCESS'
        GROUP BY category 
        ORDER BY total DESC
    """)
    fun getCategoryTotals(): Flow<List<CategoryTotal>>

    @Query("""
        SELECT bank, SUM(amount) as total 
        FROM transactions 
        WHERE status = 'SUCCESS'
        GROUP BY bank 
        ORDER BY total DESC
    """)
    fun getBankTotals(): Flow<List<BankTotal>>

    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE status = 'SUCCESS' 
        AND timestamp BETWEEN :startMs AND :endMs
    """)
    suspend fun getTotalSpentInRange(startMs: Long, endMs: Long): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): TransactionEntity?

    @Query("SELECT COUNT(*) FROM transactions WHERE status = 'SUCCESS'")
    fun getSuccessfulTransactionCount(): Flow<Int>
}
