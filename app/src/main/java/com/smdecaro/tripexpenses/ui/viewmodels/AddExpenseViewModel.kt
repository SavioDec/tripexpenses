package com.smdecaro.tripexpenses.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smdecaro.tripexpenses.data.CurrencyRepository
import com.smdecaro.tripexpenses.data.ExpenseRepository
import com.smdecaro.tripexpenses.domain.Expense
import com.smdecaro.tripexpenses.domain.ExpenseCategory
import com.smdecaro.tripexpenses.ui.SuspendState
import com.smdecaro.tripexpenses.ui.screens.AddExpenseUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class AddExpenseViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    init {
        loadCurrencies()
    }

    fun loadCurrencies() {
        viewModelScope.launch {
            _uiState.update { it.copy(currencies = SuspendState.Loading) }
            val result = try {
                SuspendState.Success(CurrencyRepository.getCurrencies())
            } catch (_: IOException) {
                SuspendState.Error
            } catch (_: HttpException) {
                SuspendState.Error
            } catch (_: SerializationException) {
                SuspendState.Error
            }
            _uiState.update { it.copy(currencies = result) }
        }
    }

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
        if (state.saveState == SuspendState.Loading) return

        _uiState.update { it.copy(saveState = SuspendState.Loading) }
        viewModelScope.launch {
            val homeCurrency = readHomeCurrency()
            val exchangeRate = homeCurrency?.let { fetchExchangeRate(state.currency, it) }
            if (homeCurrency == null || exchangeRate == null) {
                _uiState.update { it.copy(saveState = SuspendState.Error) }
                return@launch
            }

            val expense = Expense(
                id = UUID.randomUUID().toString(),
                name = state.name.trim(),
                note = state.note.trim().ifBlank { null },
                amount = amount,
                exchangeRate = exchangeRate,
                date = LocalDate.now(),
                currency = state.currency,
                homeCurrency = homeCurrency,
                category = state.category
            )
            try {
                ExpenseRepository.add(expense)
                _uiState.update { it.copy(saveState = SuspendState.Success(Unit)) }
            } catch (_: IOException) {
                _uiState.update { it.copy(saveState = SuspendState.Error) }
            }
        }
    }

    private suspend fun readHomeCurrency(): String? =
        try {
            ExpenseRepository.homeCurrency.first()
        } catch (_: IOException) {
            null
        }

    private suspend fun fetchExchangeRate(currency: String, homeCurrency: String): BigDecimal? =
        try {
            CurrencyRepository.getExchangeRate(from = currency, to = homeCurrency)
        } catch (_: IOException) {
            null
        } catch (_: HttpException) {
            null
        } catch (_: SerializationException) {
            null
        }
}