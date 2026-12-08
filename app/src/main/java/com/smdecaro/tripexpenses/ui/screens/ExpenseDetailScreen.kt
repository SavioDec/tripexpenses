package com.smdecaro.tripexpenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.smdecaro.tripexpenses.R
import com.smdecaro.tripexpenses.data.MockExpenses
import com.smdecaro.tripexpenses.domain.Expense
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    expense: Expense,
    onBackClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isConfirmingDelete by rememberSaveable { mutableStateOf(false) }

    if (isConfirmingDelete) {
        AlertDialog(
            onDismissRequest = { isConfirmingDelete = false },
            title = { Text(stringResource(R.string.delete_title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        isConfirmingDelete = false
                        onDeleteClick()
                    }
                ) {
                    Text(stringResource(R.string.delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { isConfirmingDelete = false }) {
                    Text(stringResource(R.string.delete_cancel))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.detail_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { isConfirmingDelete = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.delete_confirm)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = expense.name,
                style = MaterialTheme.typography.titleLarge
            )
            DetailRow(
                label = stringResource(R.string.detail_category),
                value = expense.category.label
            )
            HorizontalDivider()
            DetailRow(
                label = stringResource(R.string.detail_amount),
                value = "${expense.currency}: ${expense.amount.toPlainString()}"
            )
            DetailRow(
                label = stringResource(R.string.detail_rate),
                value = expense.exchangeRate.toPlainString()
            )
            DetailRow(
                label = stringResource(R.string.detail_total),
                value = "${expense.homeCurrency}: ${expense.convertedAmount.toPlainString()}"
            )
            HorizontalDivider()
            DetailRow(
                label = stringResource(R.string.detail_date),
                value = expense.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
            )
            // The note is optional: the row only exists when there is a note.
            expense.note?.let { note ->
                DetailParagraph(
                    label = stringResource(R.string.detail_note),
                    text = note
                )
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

// For free text: label on top, text below, using the full width.
@Composable
private fun DetailParagraph(
    label: String,
    text: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseDetailWithNotePreview() {
    ExpenseDetailScreen(
        expense = MockExpenses.expenses[0],
        onBackClick = {},
        onDeleteClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun ExpenseDetailWithoutNotePreview() {
    ExpenseDetailScreen(
        expense = MockExpenses.expenses[2],
        onBackClick = {},
        onDeleteClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun ExpenseDetailWithLongNotePreview() {
    ExpenseDetailScreen(
        expense = MockExpenses.expenses[0].copy(
            note = "We bought the tickets online the night before to skip the line. " +
                    "The park opens at nine, so we arrived early and started with the " +
                    "biggest rides. Lunch was at the food court inside, and we stayed " +
                    "until the fireworks at the end of the day. Remember to bring " +
                    "sunscreen and a portable charger next time."
        ),
        onBackClick = {},
        onDeleteClick = {}
    )
}