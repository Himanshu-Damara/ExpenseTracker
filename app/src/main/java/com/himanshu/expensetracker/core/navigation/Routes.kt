package com.himanshu.expensetracker.core.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Scanner : Screen("scanner")
    object Settings : Screen("settings")
    object PaymentConfirm : Screen("payment_confirm/{upiId}/{payeeName}/{amount}/{category}") {
        fun createRoute(
            upiId: String,
            payeeName: String,
            amount: String,
            category: String
        ) = "payment_confirm/$upiId/$payeeName/$amount/$category"
    }
}
