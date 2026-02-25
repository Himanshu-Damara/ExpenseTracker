package com.himanshu.expensetracker.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himanshu.expensetracker.core.utils.DateFormatter
import com.himanshu.expensetracker.core.utils.toRupees
import com.himanshu.expensetracker.presentation.home.components.*

@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting Header
        item {
            Text(
                text = "Hi, ${uiState.profileName} 👋",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = DateFormatter.formatMonthYear(System.currentTimeMillis()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Monthly Summary Card
        item {
            SummaryCard(
                totalSpent = uiState.totalSpentThisMonth,
                transactionCount = uiState.transactions.count { it.status == "SUCCESS" }
            )
        }

        // Pie Chart — Category Breakdown
        if (uiState.categoryTotals.isNotEmpty()) {
            item {
                Text(
                    text = "Spending by Category",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                PieChartCard(categoryTotals = uiState.categoryTotals)
            }
        }

        // Category List
        if (uiState.categoryTotals.isNotEmpty()) {
            items(uiState.categoryTotals) { categoryTotal ->
                CategoryCard(
                    category = categoryTotal.category,
                    amount = categoryTotal.total,
                    percentage = if (uiState.totalSpentThisMonth > 0)
                        (categoryTotal.total / uiState.totalSpentThisMonth * 100).toInt()
                    else 0
                )
            }
        }

        // Bank Breakdown
        if (uiState.bankTotals.isNotEmpty()) {
            item {
                Text(
                    text = "Bank-wise Spending",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
            items(uiState.bankTotals) { bankTotal ->
                BankBreakdownCard(bankTotal = bankTotal)
            }
        }

        // Recent Transactions
        item {
            Text(
                text = "Recent Transactions",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (uiState.transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions yet.\nScan a QR to get started!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.transactions.take(20)) { transaction ->
                TransactionItem(transaction = transaction)
            }
        }

        // Error snackbar handling
        uiState.error?.let { error ->
            item {
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
