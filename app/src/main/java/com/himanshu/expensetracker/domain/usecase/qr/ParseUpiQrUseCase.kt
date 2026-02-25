package com.himanshu.expensetracker.domain.usecase.qr

import com.himanshu.expensetracker.data.parser.UpiQrParser
import javax.inject.Inject

class ParseUpiQrUseCase @Inject constructor() {

    data class Result(
        val upiId: String,
        val payeeName: String,
        val prefillAmount: String?
    )

    sealed class ParseResult {
        data class Success(val data: Result) : ParseResult()
        object NotUpiQr : ParseResult()
        object InvalidFormat : ParseResult()
    }

    operator fun invoke(rawQrValue: String): ParseResult {
        val payload = UpiQrParser.parse(rawQrValue) ?: return ParseResult.NotUpiQr

        if (!UpiQrParser.isValidUpiId(payload.upiId)) return ParseResult.InvalidFormat

        return ParseResult.Success(
            Result(
                upiId = payload.upiId,
                payeeName = payload.payeeName,
                prefillAmount = payload.amount
            )
        )
    }
}
