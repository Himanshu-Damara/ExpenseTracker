package com.himanshu.expensetracker.presentation.scanner

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himanshu.expensetracker.core.utils.Constants
import com.himanshu.expensetracker.core.utils.UpiResultParser
import com.himanshu.expensetracker.domain.model.Transaction
import com.himanshu.expensetracker.domain.usecase.bank.DetectBankUseCase
import com.himanshu.expensetracker.domain.usecase.qr.ParseUpiQrUseCase
import com.himanshu.expensetracker.domain.usecase.transaction.AddTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val parseUpiQr: ParseUpiQrUseCase,
    private val addTransaction: AddTransactionUseCase,
    private val detectBank: DetectBankUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    // Prevent processing multiple QR detections at once
    private var isProcessingQr = false

    fun onCameraPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasCameraPermission = granted) }
    }

    fun onQrCodeDetected(rawValue: String) {
        if (isProcessingQr) return
        if (_uiState.value.scannerState !is ScannerState.Scanning) return

        isProcessingQr = true

        when (val result = parseUpiQr(rawValue)) {
            is ParseUpiQrUseCase.ParseResult.Success -> {
                _uiState.update {
                    it.copy(
                        scannerState = ScannerState.QrDetected(
                            upiId = result.data.upiId,
                            payeeName = result.data.payeeName,
                            prefillAmount = result.data.prefillAmount
                        ),
                        enteredAmount = result.data.prefillAmount ?: "",
                        selectedBank = detectBank(result.data.upiId),
                        showConfirmSheet = true
                    )
                }
            }
            is ParseUpiQrUseCase.ParseResult.NotUpiQr -> {
                _uiState.update {
                    it.copy(scannerState = ScannerState.Error("Not a UPI QR code. Please scan a valid UPI payment QR."))
                }
                resetAfterDelay()
            }
            is ParseUpiQrUseCase.ParseResult.InvalidFormat -> {
                _uiState.update {
                    it.copy(scannerState = ScannerState.Error("Invalid UPI ID format in QR code."))
                }
                resetAfterDelay()
            }
        }
    }

    fun onAmountChanged(amount: String) {
        _uiState.update { it.copy(enteredAmount = amount) }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onBankSelected(bank: String) {
        _uiState.update { it.copy(selectedBank = bank) }
    }

    fun launchUpiPayment(
        context: Context,
        upiId: String,
        payeeName: String,
        launcher: ActivityResultLauncher<Intent>
    ) {
        val amount = _uiState.value.enteredAmount
        if (amount.isBlank() || amount.toDoubleOrNull() == null) {
            _uiState.update {
                it.copy(scannerState = ScannerState.Error("Please enter a valid amount"))
            }
            return
        }

        val uri = Uri.Builder()
            .scheme(Constants.UPI_SCHEME)
            .authority(Constants.UPI_HOST)
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", payeeName)
            .appendQueryParameter("am", amount)
            .appendQueryParameter("cu", Constants.UPI_CURRENCY)
            .build()

        val intent = Intent(Intent.ACTION_VIEW, uri)

        if (intent.resolveActivity(context.packageManager) != null) {
            _uiState.update { it.copy(
                scannerState = ScannerState.LaunchingPayment,
                showConfirmSheet = false
            ) }
            launcher.launch(intent)
        } else {
            _uiState.update {
                it.copy(scannerState = ScannerState.Error("No UPI app found on this device."))
            }
        }
    }

    fun onUpiPaymentResult(responseData: String?, upiId: String, payeeName: String) {
        val result = UpiResultParser.parse(responseData)

        val category = _uiState.value.selectedCategory.ifBlank { "Other" }
        val bank = _uiState.value.selectedBank.ifBlank { "Unknown" }
        val amount = _uiState.value.enteredAmount.toDoubleOrNull() ?: 0.0

        viewModelScope.launch {
            addTransaction(
                Transaction(
                    amount = amount,
                    category = category,
                    bank = bank,
                    upiId = upiId,
                    payeeName = payeeName,
                    status = result.status,
                    transactionId = result.transactionId,
                    transactionRef = result.transactionRef
                )
            )
        }

        val message = when (result.status) {
            Constants.STATUS_SUCCESS -> "Payment of ₹$amount to $payeeName was successful!"
            Constants.STATUS_FAILURE -> "Payment failed. No amount was deducted."
            else -> "Payment status is pending. Please check your UPI app."
        }

        _uiState.update {
            it.copy(scannerState = ScannerState.PaymentResult(result.status, message))
        }
    }

    fun dismissSheet() {
        _uiState.update { it.copy(showConfirmSheet = false) }
        resetScanner()
    }

    fun resetScanner() {
        isProcessingQr = false
        _uiState.update {
            it.copy(
                scannerState = ScannerState.Scanning,
                showConfirmSheet = false,
                selectedCategory = "",
                enteredAmount = "",
                isProcessing = false
            )
        }
    }

    private fun resetAfterDelay() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000)
            resetScanner()
        }
    }
}
