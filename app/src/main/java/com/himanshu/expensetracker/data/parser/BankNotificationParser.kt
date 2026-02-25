package com.himanshu.expensetracker.data.parser

object BankNotificationParser {

    data class ParsedTransaction(
        val amount: Double,
        val bank: String,
        val upiRef: String?,
        val isDebit: Boolean
    )

    // Regex to capture amount in Indian formats: Rs. 1,234.56 / INR 1234 / ₹1,234
    private val amountRegex = Regex(
        """(?:Rs\.?\s*|INR\s*|₹\s*)([\d,]+(?:\.\d{1,2})?)""",
        RegexOption.IGNORE_CASE
    )

    // UPI reference number pattern
    private val upiRefRegex = Regex("""(?:UPI Ref|Ref No|UTR)[:\s]*([A-Z0-9]{12,22})""",
        RegexOption.IGNORE_CASE)

    // Debit keywords
    private val debitKeywords = listOf(
        "debited", "deducted", "paid", "sent", "transferred from",
        "withdrawn", "payment of", "spent"
    )

    // Credit keywords (to filter out)
    private val creditKeywords = listOf(
        "credited", "received", "refund", "cashback", "added"
    )

    // Bank detection patterns
    private val bankPatterns = mapOf(
        "SBI" to Regex("""SBI|State Bank""", RegexOption.IGNORE_CASE),
        "HDFC" to Regex("""HDFC""", RegexOption.IGNORE_CASE),
        "ICICI" to Regex("""ICICI""", RegexOption.IGNORE_CASE),
        "Axis" to Regex("""Axis\s*Bank""", RegexOption.IGNORE_CASE),
        "Kotak" to Regex("""Kotak""", RegexOption.IGNORE_CASE),
        "PNB" to Regex("""Punjab National|PNB""", RegexOption.IGNORE_CASE),
        "BOB" to Regex("""Bank of Baroda|BOB""", RegexOption.IGNORE_CASE),
        "Canara" to Regex("""Canara""", RegexOption.IGNORE_CASE),
        "Yes Bank" to Regex("""Yes\s*Bank""", RegexOption.IGNORE_CASE),
        "IndusInd" to Regex("""IndusInd""", RegexOption.IGNORE_CASE)
    )

    /**
     * Parses a notification text from a bank or UPI app.
     * Returns null if the notification is not a debit transaction.
     */
    fun parse(text: String): ParsedTransaction? {
        // Skip credit/refund notifications
        val isCredit = creditKeywords.any { text.contains(it, ignoreCase = true) }
        val isDebit = debitKeywords.any { text.contains(it, ignoreCase = true) }

        // If no debit keywords found, skip
        if (!isDebit) return null

        // Extract amount
        val amountStr = amountRegex.find(text)
            ?.groupValues?.get(1)
            ?.replace(",", "")
        val amount = amountStr?.toDoubleOrNull() ?: return null

        // Must be a positive amount
        if (amount <= 0) return null

        // Detect bank
        val bank = bankPatterns.entries
            .firstOrNull { it.value.containsMatchIn(text) }
            ?.key ?: "Unknown"

        // Extract UPI reference
        val upiRef = upiRefRegex.find(text)?.groupValues?.get(1)

        return ParsedTransaction(
            amount = amount,
            bank = bank,
            upiRef = upiRef,
            isDebit = !isCredit
        )
    }
}
