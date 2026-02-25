package com.himanshu.expensetracker.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.himanshu.expensetracker.core.utils.Constants
import com.himanshu.expensetracker.data.parser.BankNotificationParser
import com.himanshu.expensetracker.domain.model.Transaction
import com.himanshu.expensetracker.domain.repository.TransactionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * NotificationListenerService listens to UPI/bank app notifications
 * and automatically parses debit transactions.
 *
 * SETUP REQUIRED:
 * 1. Declare in AndroidManifest.xml with the correct intent-filter.
 * 2. Show an in-app disclosure screen explaining what this service reads.
 * 3. Guide the user to Settings → Notification Access to enable it.
 *
 * PLAY STORE NOTE:
 * NotificationListenerService does NOT require a Permissions Declaration Form,
 * but Google may review its use. Ensure you have a privacy policy and
 * disclosure screen explaining the data usage clearly.
 */
@AndroidEntryPoint
class TransactionNotificationListener : NotificationListenerService() {

    @Inject
    lateinit var transactionRepository: TransactionRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName ?: return
        val extras = sbn.notification?.extras ?: return

        // Only process from known UPI/bank apps
        val isUpiApp = packageName in Constants.UPI_APP_PACKAGES
        val notificationText = extras.getString(Notification.EXTRA_TEXT) ?: return
        val notificationTitle = extras.getString(Notification.EXTRA_TITLE) ?: ""

        // Also catch bank SMS-style notifications regardless of app
        val combinedText = "$notificationTitle $notificationText"

        val isRelevant = isUpiApp ||
                combinedText.contains("debited", ignoreCase = true) ||
                combinedText.contains("UPI", ignoreCase = true)

        if (!isRelevant) return

        val parsed = BankNotificationParser.parse(combinedText) ?: return

        // Only save debit transactions detected from notifications
        // These supplement (not replace) QR-scanned transactions
        serviceScope.launch {
            transactionRepository.addTransaction(
                Transaction(
                    amount = parsed.amount,
                    category = "Other", // User can update this from Home screen later
                    bank = parsed.bank,
                    upiId = "",
                    payeeName = "Auto-detected",
                    status = Constants.STATUS_SUCCESS,
                    transactionId = parsed.upiRef,
                    transactionRef = null
                )
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // serviceScope will be cleaned up automatically via SupervisorJob
    }
}
