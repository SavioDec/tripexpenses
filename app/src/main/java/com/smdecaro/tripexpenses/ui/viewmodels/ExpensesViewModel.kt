package com.smdecaro.tripexpenses.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smdecaro.tripexpenses.data.ExpenseRepository
import com.smdecaro.tripexpenses.domain.Expense
import com.smdecaro.tripexpenses.ui.SuspendState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class ExpensesViewModel : ViewModel() {
    val expenses: StateFlow<SuspendState<List<Expense>>> = ExpenseRepository.expenses
        .map<List<Expense>, SuspendState<List<Expense>>> { SuspendState.Success(it) }
        .catch { emit(SuspendState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SuspendState.Loading)

    fun delete(expenseId: String) {
        viewModelScope.launch {
            try {
                ExpenseRepository.delete(expenseId)
            } catch (_: IOException) {
                // The expense stays in the list, so the user sees it was not deleted.
            }
        }
    }
}
