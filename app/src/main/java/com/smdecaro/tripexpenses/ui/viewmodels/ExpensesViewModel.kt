package com.smdecaro.tripexpenses.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.smdecaro.tripexpenses.data.ExpenseRepository
import com.smdecaro.tripexpenses.domain.Expense
import kotlinx.coroutines.flow.StateFlow

class ExpensesViewModel : ViewModel() {
    val expenses: StateFlow<List<Expense>> = ExpenseRepository.expenses

    fun delete(expenseId: String) {
        ExpenseRepository.delete(expenseId)
    }
}