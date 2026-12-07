package com.smdecaro.tripexpenses.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

data class Expense(
    val id: String,
    val name: String,
    val note: String?,
    val amount: BigDecimal,
    val exchangeRate: BigDecimal, // TODO: Decide whether it should be required once the API is implemented
    val date: LocalDate,
    val currency: String,
    val homeCurrency: String,
    val category: ExpenseCategory = ExpenseCategory.OTHER
) {
    val convertedAmount: BigDecimal
        get() = amount.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP)
}
