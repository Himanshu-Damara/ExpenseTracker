package com.himanshu.expensetracker.presentation.scanner

sealed class ScannerState {
    object Scanning : ScannerState()
    data class QrDetected(
        val upiId: String,
        val payeeName: String,
        val prefillAmount: String?
    ) : ScannerState()
    object LaunchingPayment : ScannerState()
    data class PaymentResult(val status: String, val message: String) : ScannerState()
    data class Error(val message: String) : ScannerState()
}

data class ScannerUiState(
    val scannerState: ScannerState = ScannerState.Scanning,
    val showConfirmSheet: Boolean = false,
    val selectedCategory: String = "",
    val enteredAmount: String = "",
    val selectedBank: String = "",
    val isProcessing: Boolean = false,
    val hasCameraPermission: Boolean = false
)
