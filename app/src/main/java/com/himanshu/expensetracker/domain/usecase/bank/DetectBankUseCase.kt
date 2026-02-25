package com.himanshu.expensetracker.domain.usecase.bank

import javax.inject.Inject

class DetectBankUseCase @Inject constructor() {

    operator fun invoke(upiId: String): String {
        val suffix = upiId.substringAfter("@").lowercase()
        return when {
            suffix.contains("sbi") || suffix.contains("oksbi") -> "SBI"
            suffix.contains("hdfc") -> "HDFC"
            suffix.contains("icici") || suffix.contains("okicici") -> "ICICI"
            suffix.contains("axis") || suffix.contains("okaxis") -> "Axis"
            suffix.contains("kotak") -> "Kotak"
            suffix.contains("pnb") -> "PNB"
            suffix.contains("bob") || suffix.contains("barodampay") -> "BOB"
            suffix.contains("canara") -> "Canara"
            suffix.contains("yesbank") -> "Yes Bank"
            suffix.contains("indusind") -> "IndusInd"
            suffix.contains("paytm") -> "Paytm Payments Bank"
            suffix.contains("airtel") -> "Airtel Payments Bank"
            else -> "Unknown"
        }
    }
}
