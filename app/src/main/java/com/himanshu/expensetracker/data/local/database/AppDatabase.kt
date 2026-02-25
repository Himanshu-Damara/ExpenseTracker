package com.himanshu.expensetracker.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.himanshu.expensetracker.data.local.dao.TransactionDao
import com.himanshu.expensetracker.data.local.dao.ProfileDao
import com.himanshu.expensetracker.data.local.entity.TransactionEntity
import com.himanshu.expensetracker.data.local.entity.ProfileEntity

@Database(
    entities = [TransactionEntity::class, ProfileEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun profileDao(): ProfileDao
}
