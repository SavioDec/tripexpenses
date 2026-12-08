package com.smdecaro.tripexpenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.smdecaro.tripexpenses.R
import com.smdecaro.tripexpenses.data.MockExpenses
import com.smdecaro.tripexpenses.domain.Expense
import com.smdecaro.tripexpenses.ui.SuspendState

@Composable
fun ExpenseListScreen(
    expenses: SuspendState<List<Expense>>,
    onExpenseClick: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.list_add)
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (expenses) {
            SuspendState.Loading -> CenteredBox(contentModifier) { CircularProgressIndicator() }
            SuspendState.Error -> CenteredBox(contentModifier) {
                Text(stringResource(R.string.list_error))
            }

            is SuspendState.Success -> if (expenses.data.isEmpty()) {
                CenteredBox(contentModifier) { Text(stringResource(R.string.list_empty)) }
            } else {
                LazyColumn(
                    modifier = contentModifier,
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
        onExpenseClick = {},
        onAddClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyExpenseListPreview() {
    ExpenseListScreen(
        expenses = SuspendState.Success(emptyList()),
        onExpenseClick = {},
        onAddClick = {}
    )
}
