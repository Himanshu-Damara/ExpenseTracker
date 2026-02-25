package com.himanshu.expensetracker.data.parser

import android.net.Uri

object UpiQrParser {

    data class UpiPayload(
        val upiId: String,
        val payeeName: String,
        val amount: String?,      // Pre-filled amount (optional in QR)
        val transactionNote: String?,
        val merchantCode: String?
    )

    /**
     * Parses a raw QR code string and extracts UPI payment details.
     * Valid UPI QR format: upi://pay?pa=UPI_ID&pn=NAME&am=AMOUNT&...
     *
     * Returns null if:
     * - The QR is not a UPI QR code
     * - Required fields (pa = UPI ID) are missing
     */
    fun parse(rawValue: String): UpiPayload? {
        // Must start with upi://pay
        if (!rawValue.startsWith("upi://pay", ignoreCase = true)) return null

        return try {
            val uri = Uri.parse(rawValue)

            // 'pa' (payee address = UPI ID) is mandatory
            val upiId = uri.getQueryParameter("pa")
                ?.trim()
                ?.takeIf { it.isNotBlank() } ?: return null

            // Basic UPI ID format validation: something@something
            if (!upiId.contains("@")) return null

            val payeeName = uri.getQueryParameter("pn")
                ?.trim()
                ?.takeIf { it.isNotBlank() } ?: "Unknown Payee"

            UpiPayload(
                upiId = upiId,
                payeeName = payeeName,
                amount = uri.getQueryParameter("am")?.takeIf { it.isNotBlank() },
                transactionNote = uri.getQueryParameter("tn")?.takeIf { it.isNotBlank() },
                merchantCode = uri.getQueryParameter("mc")?.takeIf { it.isNotBlank() }
            )
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Validates if a given string is a UPI ID.
     * Format: localpart@bankcode  e.g., 9876543210@upi, name@oksbi
     */
    fun isValidUpiId(upiId: String): Boolean {
        val upiRegex = Regex("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z]{2,}$")
        return upiRegex.matches(upiId.trim())
    }
}
