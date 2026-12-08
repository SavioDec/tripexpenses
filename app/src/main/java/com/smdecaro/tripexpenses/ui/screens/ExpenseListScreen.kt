package com.smdecaro.tripexpenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.smdecaro.tripexpenses.R
import com.smdecaro.tripexpenses.data.MockExpenses
import com.smdecaro.tripexpenses.domain.CurrencyOption
import com.smdecaro.tripexpenses.domain.Expense
import com.smdecaro.tripexpenses.ui.SuspendState

data class HomeCurrencyUiState(
    val selected: String = "BRL",
    val currencies: SuspendState<List<CurrencyOption>> = SuspendState.Loading,
    val conversion: SuspendState<Unit>? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    expenses: SuspendState<List<Expense>>,
    homeCurrency: HomeCurrencyUiState,
    onHomeCurrencyChange: (String) -> Unit,
    onRetryCurrenciesClick: () -> Unit,
    onExpenseClick: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConverting = homeCurrency.conversion == SuspendState.Loading

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    HomeCurrencyAction(
                        state = homeCurrency,
                        onHomeCurrencyChange = onHomeCurrencyChange,
                        onRetryClick = onRetryCurrenciesClick,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        },
        floatingActionButton = {
            // Hidden while converting, so no expense is added with the old currency.
            if (!isConverting) {
                FloatingActionButton(onClick = onAddClick) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.list_add)
                    )
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        Column(modifier = contentModifier) {
            if (homeCurrency.conversion == SuspendState.Error) {
                Text(
                    text = stringResource(R.string.list_conversion_error),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            val listModifier = Modifier
                .fillMaxWidth()
                .weight(1f)

            when {
                isConverting || expenses == SuspendState.Loading ->
                    CenteredBox(listModifier) { CircularProgressIndicator() }

                expenses !is SuspendState.Success -> CenteredBox(listModifier) {
                    Text(stringResource(R.string.list_error))
                }

                expenses.data.isEmpty() ->
                    CenteredBox(listModifier) { Text(stringResource(R.string.list_empty)) }

                else -> LazyColumn(
                    modifier = listModifier,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(expenses.data, key = { it.id }) { expense ->
                        ExpenseItem(
                            expense = expense,
                            onClick = { onExpenseClick(expense.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCurrencyAction(
    state: HomeCurrencyUiState,
    onHomeCurrencyChange: (String) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (val currencies = state.currencies) {
        SuspendState.Loading -> CircularProgressIndicator(modifier = modifier.size(24.dp))
        SuspendState.Error -> TextButton(onClick = onRetryClick, modifier = modifier) {
            Text(stringResource(R.string.list_retry_currencies))
        }

        is SuspendState.Success -> if (currencies.data.isEmpty()) {
            Text(text = stringResource(R.string.currency_empty), modifier = modifier)
        } else {
            CurrencyPicker(
                selected = state.selected,
                currencies = currencies.data,
                onSelect = onHomeCurrencyChange,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun CenteredBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        content()
    }
}

@Composable
fun ExpenseItem(expense: Expense, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = expense.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${expense.homeCurrency}: ${expense.convertedAmount.toPlainString()}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                text = expense.category.label,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = "${expense.currency}: ${expense.amount.toPlainString()}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseListPreview() {
    ExpenseListScreen(
        expenses = SuspendState.Success(MockExpenses.expenses),
        homeCurrency = HomeCurrencyUiState(
            currencies = SuspendState.Success(listOf(CurrencyOption("BRL", "Brazilian Real")))
        ),
        onHomeCurrencyChange = {},
        onRetryCurrenciesClick = {},
        onExpenseClick = {},
        onAddClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyExpenseListPreview() {
    ExpenseListScreen(
        expenses = SuspendState.Success(emptyList()),
        homeCurrency = HomeCurrencyUiState(
            currencies = SuspendState.Success(listOf(CurrencyOption("BRL", "Brazilian Real")))
        ),
        onHomeCurrencyChange = {},
        onRetryCurrenciesClick = {},
        onExpenseClick = {},
        onAddClick = {}
    )
}
