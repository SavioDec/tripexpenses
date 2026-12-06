package com.smdecaro.tripexpenses.domain

import java.math.BigDecimal
import java.time.LocalDate

data class Expense(
    val id: String,
    val name: String,
    val note: String?,
    val amount: BigDecimal,
    val exchangeRate: BigDecimal, // TODO: Definir se será ou não obrigatório qunado for implementar a API
    val date: LocalDate,
    val currency: String,
    val category: ExpenseCategory = ExpenseCategory.OTHER
)