package com.smdecaro.tripexpenses.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.smdecaro.tripexpenses.data.ExpenseRepository
import com.smdecaro.tripexpenses.domain.Expense
import com.smdecaro.tripexpenses.domain.ExpenseCategory
import com.smdecaro.tripexpenses.ui.screens.AddExpenseUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class AddExpenseViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onAmountChange(amount: String) {
        _uiState.update { it.copy(amount = amount) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun onCategoryChange(category: ExpenseCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun onCurrencyChange(currency: String) {
        _uiState.update { it.copy(currency = currency) }
    }

    fun save() {
        val state = _uiState.value
        val amount = state.parsedAmount ?: return

        ExpenseRepository.add(
            Expense(
                id = UUID.randomUUID().toString(),
                name = state.name.trim(),
                note = state.note.trim().ifBlank { null },
                amount = amount,
                exchangeRate = BigDecimal.ONE, // TODO: Fetch the rate from the API
                date = LocalDate.now(),
                currency = state.currency,
                homeCurrency = "BRL",
                category = state.category
            )
        )


    }
}