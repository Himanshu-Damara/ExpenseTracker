package com.himanshu.expensetracker.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himanshu.expensetracker.core.utils.DateFormatter
import com.himanshu.expensetracker.domain.usecase.profile.GetProfileUseCase
import com.himanshu.expensetracker.domain.usecase.transaction.GetBankTotalsUseCase
import com.himanshu.expensetracker.domain.usecase.transaction.GetCategoryTotalsUseCase
import com.himanshu.expensetracker.domain.usecase.transaction.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase,
    private val getCategoryTotals: GetCategoryTotalsUseCase,
    private val getBankTotals: GetBankTotalsUseCase,
    private val getProfile: GetProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeTransactions()
        observeCategoryTotals()
        observeBankTotals()
        observeProfile()
        loadTotalSpent()
    }

    private fun observeTransactions() {
        viewModelScope.launch {
            getTransactions()
                .catch { e -> _uiState.update { it.copy(error = e.message) } }
                .collect { transactions ->
                    _uiState.update {
                        it.copy(transactions = transactions, isLoading = false)
                    }
                }
        }
    }

    private fun observeCategoryTotals() {
        viewModelScope.launch {
            getCategoryTotals()
                .catch { e -> _uiState.update { it.copy(error = e.message) } }
                .collect { totals ->
                    _uiState.update { it.copy(categoryTotals = totals) }
                }
        }
    }

    private fun observeBankTotals() {
        viewModelScope.launch {
            getBankTotals()
                .catch { e -> _uiState.update { it.copy(error = e.message) } }
                .collect { totals ->
                    _uiState.update { it.copy(bankTotals = totals) }
                }
        }
    }

    private fun observeProfile() {
        viewModelScope.launch {
            getProfile()
                .catch { }
                .collect { profile ->
                    _uiState.update { it.copy(profileName = profile?.name ?: "User") }
                }
        }
    }

    private fun loadTotalSpent() {
        viewModelScope.launch {
            val startMs = DateFormatter.getStartOfMonth()
            val endMs = DateFormatter.getEndOfMonth()
            // Observe transactions and compute total each time they update
            getTransactions(startMs, endMs)
                .catch { }
                .collect { transactions ->
                    val total = transactions
                        .filter { it.status == "SUCCESS" }
                        .sumOf { it.amount }
                    _uiState.update { it.copy(totalSpentThisMonth = total) }
                }
        }
    }

    fun onPeriodSelected(period: Period) {
        _uiState.update { it.copy(selectedPeriod = period) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
