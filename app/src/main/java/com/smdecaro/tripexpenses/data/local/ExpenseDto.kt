package com.smdecaro.tripexpenses.data.local

import com.smdecaro.tripexpenses.domain.Expense
import com.smdecaro.tripexpenses.domain.ExpenseCategory
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.LocalDate

@Serializable
data class ExpenseDto(
    val id: String,
    val name: String,
    val note: String? = null,
    val amount: String,
    val exchangeRate: String,
    val date: String,
    val currency: String,
    val homeCurrency: String,
    val category: String
)

fun Expense.toDto() = ExpenseDto(
    id = id,
    name = name,
    note = note,
    amount = amount.toPlainString(),
    exchangeRate = exchangeRate.toPlainString(),
    date = date.toString(),
    currency = currency,
    homeCurrency = homeCurrency,
    category = category.name
)

fun ExpenseDto.toDomain() = Expense(
    id = id,
    name = name,
    note = note,
    amount = BigDecimal(amount),
    exchangeRate = BigDecimal(exchangeRate),
    date = LocalDate.parse(date),
    currency = currency,
    homeCurrency = homeCurrency,
    category = ExpenseCategory.entries.firstOrNull { it.name == category } ?: ExpenseCategory.OTHER
)