package com.himanshu.expensetracker.core.utils

import com.himanshu.expensetracker.core.utils.Constants.STATUS_FAILURE
import com.himanshu.expensetracker.core.utils.Constants.STATUS_PENDING
import com.himanshu.expensetracker.core.utils.Constants.STATUS_SUCCESS

object UpiResultParser {

    /**
     * Parses the response string returned by UPI apps after payment.
     * The response is returned as an Intent extra "response".
     *
     * Typical successful response:
     * "txnId=ABC123&responseCode=00&Status=SUCCESS&txnRef=REF123"
     *
     * Typical failure response:
     * "txnId=&responseCode=ZM&Status=FAILURE&txnRef="
     */
    data class UpiResult(
        val status: String,
        val transactionId: String?,
        val transactionRef: String?,
        val responseCode: String?
    )

    fun parse(response: String?): UpiResult {
        if (response.isNullOrBlank()) {
            return UpiResult(STATUS_PENDING, null, null, null)
        }

        // Parse query-style response string
        val params = response.split("&").associate { param ->
            val parts = param.split("=", limit = 2)
            if (parts.size == 2) parts[0].trim() to parts[1].trim()
            else parts[0].trim() to ""
        }

        val status = when {
            params["Status"]?.equals("SUCCESS", ignoreCase = true) == true -> STATUS_SUCCESS
            params["Status"]?.equals("FAILURE", ignoreCase = true) == true -> STATUS_FAILURE
            params["Status"]?.equals("SUBMITTED", ignoreCase = true) == true -> STATUS_PENDING
            else -> STATUS_PENDING
        }

        return UpiResult(
            status = status,
            transactionId = params["txnId"]?.takeIf { it.isNotBlank() },
            transactionRef = params["txnRef"]?.takeIf { it.isNotBlank() },
            responseCode = params["responseCode"]?.takeIf { it.isNotBlank() }
        )
    }
}
