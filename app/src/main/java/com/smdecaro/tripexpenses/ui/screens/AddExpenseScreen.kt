package com.smdecaro.tripexpenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.smdecaro.tripexpenses.R
import com.smdecaro.tripexpenses.domain.CurrencyOption
import com.smdecaro.tripexpenses.domain.ExpenseCategory
import com.smdecaro.tripexpenses.ui.SuspendState
import java.math.BigDecimal
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme

data class AddExpenseUiState(
    val name: String = "",
    val amount: String = "",
    val note: String = "",
    val category: ExpenseCategory = ExpenseCategory.OTHER,
    val currency: String = "USD",
    val currencies: SuspendState<List<CurrencyOption>> = SuspendState.Loading,
    val saveState: SuspendState<Unit>? = null
) {
    val parsedAmount: BigDecimal?
        get() = amount.replace(',', '.').toBigDecimalOrNull()

    val canSave: Boolean
        get() = name.isNotBlank() && (parsedAmount?.signum() ?: 0) > 0 && saveState != SuspendState.Loading
}

@Composable
fun AddExpenseScreen(
    state: AddExpenseUiState,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onCategoryChange: (ExpenseCategory) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onRetryClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = state.name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.add_name)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.amount,
            onValueChange = onAmountChange,
            label = { Text(stringResource(R.string.add_amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Text(stringResource(R.string.add_currency))
        when (val currencies = state.currencies) {
            SuspendState.Loading -> CircularProgressIndicator()
            SuspendState.Error -> {
                Text(stringResource(R.string.currency_error))
                TextButton(onClick = onRetryClick) {
                    Text(stringResource(R.string.retry))
                }
            }

            is SuspendState.Success -> if (currencies.data.isEmpty()) {
                Text(stringResource(R.string.currency_empty))
            } else {
                CurrencyPicker(
                    selected = state.currency,
                    currencies = currencies.data,
                    onSelect = onCurrencyChange
                )
            }
        }
        OutlinedTextField(
            value = state.note,
            onValueChange = onNoteChange,
            label = { Text(stringResource(R.string.add_note)) },
            modifier = Modifier.fillMaxWidth()
        )
        Text(stringResource(R.string.add_category))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExpenseCategory.entries.forEach { category ->
                FilterChip(
                    selected = category == state.category,
                    onClick = { onCategoryChange(category) },
                    label = { Text(category.label) }
                )
            }
        }
        if (state.saveState == SuspendState.Error) {
            Text(
                text = stringResource(R.string.add_save_error),
                color = MaterialTheme.colorScheme.error
            )
        }
        Button(
            onClick = onSaveClick,
            enabled = state.canSave,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.saveState == SuspendState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text(stringResource(R.string.add_save))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddExpensePreview() {
    AddExpenseScreen(
        state = AddExpenseUiState(
            name = "Coffee",
            amount = "4.50",
            currencies = SuspendState.Success(
                listOf(CurrencyOption("USD", "US Dollar")))
            ),
            onNameChange = {},
            onAmountChange = {},
            onNoteChange = {},
            onCategoryChange = {},
            onCurrencyChange = {},
            onRetryClick = {},
            onSaveClick = {},
        )
}