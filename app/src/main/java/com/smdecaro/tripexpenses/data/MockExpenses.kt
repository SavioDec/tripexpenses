package com.smdecaro.tripexpenses.data

import com.smdecaro.tripexpenses.domain.Expense
import com.smdecaro.tripexpenses.domain.ExpenseCategory
import java.math.BigDecimal
import java.time.LocalDate

object MockExpenses {
    val expenses = listOf(
        Expense(
            id = "1",
            name = "Universal Park",
            note = "Tickets for Universal Park",
            amount = BigDecimal("80.99"),
            exchangeRate = BigDecimal("5.70"),
            date = LocalDate.of(2026, 11, 30),
            currency = "USD",
            homeCurrency = "BRL",
            category = ExpenseCategory.SIGHTSEEING
        ),
        Expense(
            id = "2",
            name = "Boulevard Gastro Park",
            note = "Lunch at the Boulevard Gastro Park",
            amount = BigDecimal("110.30"),
            exchangeRate = BigDecimal("5.70"),
            date = LocalDate.of(2026, 12, 1),
            currency = "USD",
            homeCurrency = "BRL",
            category = ExpenseCategory.FOOD
        ),
        Expense(
            id = "3",
            name = "Metro day pass",
            note = null,
            amount = BigDecimal("16.50"),
            exchangeRate = BigDecimal("6.20"),
            date = LocalDate.of(2026, 12, 2),
            currency = "EUR",
            homeCurrency = "BRL",
            category = ExpenseCategory.TRANSPORT
        ),
        Expense(
            id = "4",
            name = "Souvenirs",
            note = "Gifts for the family",
            amount = BigDecimal("8500"),
            exchangeRate = BigDecimal("0.037"),
            date = LocalDate.of(2026, 12, 3),
            currency = "JPY",
            homeCurrency = "BRL"
        ),
        Expense(
            id = "5",
            name = "Dinner at the rooftop restaurant with the whole group near the old town square",
            note = null,
            amount = BigDecimal("142.80"),
            exchangeRate = BigDecimal("7.30"),
            date = LocalDate.of(2026, 12, 4),
            currency = "GBP",
            homeCurrency = "BRL",
            category = ExpenseCategory.FOOD
        ),
    )
}
