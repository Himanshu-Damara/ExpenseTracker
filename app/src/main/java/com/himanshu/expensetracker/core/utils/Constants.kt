package com.himanshu.expensetracker.core.utils

object Constants {

    // Database
    const val DATABASE_NAME = "expense_tracker_db"

    // DataStore
    const val DATASTORE_NAME = "user_preferences"
    const val KEY_DARK_MODE = "dark_mode"
    const val KEY_PROFILE_NAME = "profile_name"

    // UPI
    const val UPI_SCHEME = "upi"
    const val UPI_HOST = "pay"
    const val UPI_CURRENCY = "INR"

    // Transaction Status
    const val STATUS_SUCCESS = "SUCCESS"
    const val STATUS_FAILURE = "FAILURE"
    const val STATUS_PENDING = "PENDING"

    // Expense Categories
    val CATEGORIES = listOf(
        "Food & Dining",
        "Groceries",
        "Transport",
        "Shopping",
        "Entertainment",
        "Bills & Utilities",
        "Healthcare",
        "Education",
        "Travel",
        "Other"
    )

    // Banks (for manual selection fallback)
    val BANKS = listOf(
        "SBI",
        "HDFC",
        "ICICI",
        "Axis",
        "Kotak",
        "PNB",
        "BOB",
        "Canara",
        "Other"
    )

    // Known UPI app packages (for notification listener filtering)
    val UPI_APP_PACKAGES = setOf(
        "com.phonepe.app",
        "com.google.android.apps.nbu.paisa.user",  // Google Pay
        "net.one97.paytm",
        "com.amazon.mShop.android.shopping",         // Amazon Pay
        "in.org.npci.upiapp",                        // BHIM
        "com.sbi.lotusintouch",
        "com.hdfcbank.payzapp",
        "com.icici.iMobileApp"
    )
}
