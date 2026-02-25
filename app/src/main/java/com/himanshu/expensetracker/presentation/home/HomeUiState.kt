package com.himanshu.expensetracker.presentation.home

import com.himanshu.expensetracker.domain.model.BankTotal
import com.himanshu.expensetracker.domain.model.CategoryTotal
import com.himanshu.expensetracker.domain.model.Transaction

enum class Period { WEEKLY, MONTHLY, ALL }

data class HomeUiState(
    val isLoading: Boolean = true,
    val transactions: List<Transaction> = emptyList(),
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val bankTotals: List<BankTotal> = emptyList(),
    val totalSpentThisMonth: Double = 0.0,
    val selectedPeriod: Period = Period.MONTHLY,
    val profileName: String = "User",
    val error: String? = null
)
