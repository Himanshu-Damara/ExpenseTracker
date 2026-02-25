package com.himanshu.expensetracker.core.di

import com.himanshu.expensetracker.data.repository.TransactionRepositoryImpl
import com.himanshu.expensetracker.data.repository.ProfileRepositoryImpl
import com.himanshu.expensetracker.domain.repository.TransactionRepository
import com.himanshu.expensetracker.domain.repository.ProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: ProfileRepositoryImpl
    ): ProfileRepository
}
