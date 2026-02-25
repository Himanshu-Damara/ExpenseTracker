package com.himanshu.expensetracker.presentation.scanner

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himanshu.expensetracker.presentation.scanner.components.CameraPreview
import com.himanshu.expensetracker.presentation.scanner.components.QrOverlay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onNavigateBack: () -> Unit,
    viewModel: ScannerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Camera permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onCameraPermissionResult(granted) }

    // UPI payment launcher
    val upiLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val qrState = uiState.scannerState
        val responseData = result.data?.getStringExtra("response")
        if (qrState is ScannerState.QrDetected) {
            viewModel.onUpiPaymentResult(responseData, qrState.upiId, qrState.payeeName)
        } else {
            // If we've already moved to LaunchingPayment, read UPI/payee from saved state
            // In production, you'd store these in ViewModel before launching
            viewModel.onUpiPaymentResult(responseData, "", "")
        }
    }

    // Request camera permission on first launch
    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan UPI QR") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                !uiState.hasCameraPermission -> {
                    // No permission granted
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Camera permission is required to scan QR codes.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                            Text("Grant Permission")
                        }
                    }
                }

                uiState.scannerState is ScannerState.PaymentResult -> {
                    val resultState = uiState.scannerState as ScannerState.PaymentResult
                    PaymentResultView(
                        status = resultState.status,
                        message = resultState.message,
                        onDone = {
                            viewModel.resetScanner()
                            onNavigateBack()
                        },
                        onScanAgain = { viewModel.resetScanner() },
                        modifier = Modifier.align(Alignment.Center).padding(32.dp)
                    )
                }

                else -> {
                    // Camera Preview + Overlay
                    CameraPreview(
                        modifier = Modifier.fillMaxSize(),
                        onQrCodeDetected = viewModel::onQrCodeDetected
                    )
                    QrOverlay(modifier = Modifier.fillMaxSize())

                    // Error Toast
                    if (uiState.scannerState is ScannerState.Error) {
                        val error = (uiState.scannerState as ScannerState.Error).message
                        Snackbar(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(error, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }

            // Payment Confirmation Bottom Sheet
            val qrState = uiState.scannerState
            if (uiState.showConfirmSheet && qrState is ScannerState.QrDetected) {
                PaymentConfirmSheet(
                    upiId = qrState.upiId,
                    payeeName = qrState.payeeName,
                    amount = uiState.enteredAmount,
                    selectedCategory = uiState.selectedCategory,
                    selectedBank = uiState.selectedBank,
                    onAmountChange = viewModel::onAmountChanged,
                    onCategorySelected = viewModel::onCategorySelected,
                    onBankSelected = viewModel::onBankSelected,
                    onConfirm = {
                        viewModel.launchUpiPayment(context, qrState.upiId, qrState.payeeName, upiLauncher)
                    },
                    onDismiss = viewModel::dismissSheet
                )
            }
        }
    }
}

@Composable
fun PaymentResultView(
    status: String,
    message: String,
    onDone: () -> Unit,
    onScanAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSuccess = status == "SUCCESS"
    val color = if (isSuccess) Color(0xFF27AE60) else if (status == "FAILURE") Color(0xFFE74C3C)
    else Color(0xFFF39C12)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isSuccess) "✅" else if (status == "FAILURE") "❌" else "⏳",
            style = MaterialTheme.typography.displayLarge
        )
        Text(text = status, style = MaterialTheme.typography.headlineMedium, color = color)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Home")
        }
        OutlinedButton(onClick = onScanAgain, modifier = Modifier.fillMaxWidth()) {
            Text("Scan Another QR")
        }
    }
}
