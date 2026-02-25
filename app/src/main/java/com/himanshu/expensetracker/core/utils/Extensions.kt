package com.himanshu.expensetracker.core.utils

import java.text.NumberFormat
import java.util.*

// Format Double as Indian Rupees: ₹1,234.56
fun Double.toRupees(): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(this)
}

// Truncate long UPI IDs for display: "verylongupiid@bank" → "verylongupi...@bank"
fun String.truncateUpiId(maxLength: Int = 20): String {
    if (length <= maxLength) return this
    val atIndex = lastIndexOf('@')
    return if (atIndex != -1) {
        val handle = substring(0, atIndex)
        val domain = substring(atIndex)
        if (handle.length > maxLength - domain.length - 3) {
            "${handle.take(maxLength - domain.length - 3)}...$domain"
        } else this
    } else "${take(maxLength - 3)}..."
}

// Capitalize first letter of each word
fun String.toTitleCase(): String =
    split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { it.uppercase() }
    }

// Safe string to Double
fun String.toSafeDouble(): Double? = this.trim().toDoubleOrNull()

// Check if string is valid UPI amount (positive, up to 2 decimal places)
fun String.isValidAmount(): Boolean {
    val amount = toDoubleOrNull() ?: return false
    return amount > 0 && amount <= 100000.0 // UPI limit ₹1 lakh per transaction
}
