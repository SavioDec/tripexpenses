package com.smdecaro.tripexpenses.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smdecaro.tripexpenses.data.CurrencyRepository
import com.smdecaro.tripexpenses.data.ExpenseRepository
import com.smdecaro.tripexpenses.domain.Expense
import com.smdecaro.tripexpenses.ui.SuspendState
import com.smdecaro.tripexpenses.ui.screens.HomeCurrencyUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class HomeCurrencyViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeCurrencyUiState())
    val uiState: StateFlow<HomeCurrencyUiState> = _uiState.asStateFlow()

    init {
        observeHomeCurrency()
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

    fun onHomeCurrencyChange(currency: String) {
        val state = _uiState.value
        if (currency == state.selected || state.conversion == SuspendState.Loading) return

        _uiState.update { it.copy(conversion = SuspendState.Loading) }
        viewModelScope.launch {
            val result = try {
                val expenses = ExpenseRepository.expenses.first()
                val converted = convert(expenses, currency)
                if (converted == null) {
                    SuspendState.Error
                } else {
                    ExpenseRepository.changeHomeCurrency(currency, converted)
                    null
                }
            } catch (_: IOException) {
                SuspendState.Error
            } catch (_: HttpException) {
                SuspendState.Error
            } catch (_: SerializationException) {
                SuspendState.Error
            }
            _uiState.update { it.copy(conversion = result) }
        }
    }

    private fun observeHomeCurrency() {
        viewModelScope.launch {
            ExpenseRepository.homeCurrency
                // The list already shows the storage error, so the default is kept here.
                .catch { }
                .collect { currency -> _uiState.update { it.copy(selected = currency) } }
        }
    }

    // Each expense uses the rate of its own date. Returns null if any rate is missing.
    private suspend fun convert(expenses: List<Expense>, currency: String): List<Expense>? =
        expenses.map { expense ->
            val rate = CurrencyRepository.getExchangeRate(
                from = expense.currency,
                to = currency,
                date = expense.date
            ) ?: return null
            expense.copy(exchangeRate = rate, homeCurrency = currency)
        }
}
