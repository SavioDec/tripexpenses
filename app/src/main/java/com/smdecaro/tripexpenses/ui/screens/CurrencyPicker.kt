package com.smdecaro.tripexpenses.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.smdecaro.tripexpenses.R
import com.smdecaro.tripexpenses.domain.CurrencyOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPicker(
    selected: String,
    currencies: List<CurrencyOption>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    AssistChip(
        onClick = { isOpen = true },
        label = { Text(selected) },
        modifier = modifier
    )

    if (isOpen) {
        val filtered = currencies.filter {
            it.code.contains(query, ignoreCase = true) ||
                    it.name.contains(query, ignoreCase = true)
        }
        ModalBottomSheet(onDismissRequest = { isOpen = false }) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.currency_search)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            LazyColumn {
                items(filtered, key = { it.code }) { currency ->
                    ListItem(
                        headlineContent = { Text(currency.code) },
                        supportingContent = { Text(currency.name) },
                        modifier = Modifier.clickable {
                            onSelect(currency.code)
                            query = ""
                            isOpen = false
                        }
                    )
                }
            }
        }
    }
}