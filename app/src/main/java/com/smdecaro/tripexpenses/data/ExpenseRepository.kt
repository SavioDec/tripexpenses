package com.smdecaro.tripexpenses.data

import com.smdecaro.tripexpenses.domain.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object ExpenseRepository {
    private val _expenses = MutableStateFlow(MockExpenses.expenses)
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    fun add(expense: Expense) {
        _expenses.update { it + expense }
    }

    fun delete(expenseId: String) {
        _expenses.update { expenses -> expenses.filterNot { it.id == expenseId } }
    }
}