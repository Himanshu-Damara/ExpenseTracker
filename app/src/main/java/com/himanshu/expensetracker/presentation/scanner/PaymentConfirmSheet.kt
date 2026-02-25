package com.himanshu.expensetracker.presentation.scanner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.himanshu.expensetracker.core.utils.Constants
import com.himanshu.expensetracker.core.utils.isValidAmount
import com.himanshu.expensetracker.core.utils.truncateUpiId
import com.himanshu.expensetracker.presentation.scanner.components.CategorySelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentConfirmSheet(
    upiId: String,
    payeeName: String,
    amount: String,
    selectedCategory: String,
    selectedBank: String,
    onAmountChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onBankSelected: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Confirm Payment", style = MaterialTheme.typography.headlineSmall)

            // Payee info
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("To", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(payeeName, style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("UPI ID", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(upiId.truncateUpiId(), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Amount Input
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = { Text("Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = amount.isNotBlank() && !amount.isValidAmount(),
                supportingText = {
                    if (amount.isNotBlank() && !amount.isValidAmount()) {
                        Text("Enter a valid amount (max ₹1,00,000)")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Category Selector
            CategorySelector(
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected
            )

            // Bank Selector
            Column {
                Text("Select Bank (used for this payment)", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                ExposedDropdownMenuBankSelector(
                    selectedBank = selectedBank,
                    onBankSelected = onBankSelected
                )
            }

            // Pay Button
            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = amount.isValidAmount() && selectedCategory.isNotBlank()
            ) {
                Text("Pay ₹$amount", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExposedDropdownMenuBankSelector(
    selectedBank: String,
    onBankSelected: (String) -> Unit
) {
    var expanded = false

    ExposedDropdownMenuBox(
        expanded = false,
        onExpandedChange = { }
    ) {
        OutlinedTextField(
            value = selectedBank.ifBlank { "Select Bank" },
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = false) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = false, onDismissRequest = { }) {
            Constants.BANKS.forEach { bank ->
                DropdownMenuItem(
                    text = { Text(bank) },
                    onClick = { onBankSelected(bank) }
                )
            }
        }
    }
}
