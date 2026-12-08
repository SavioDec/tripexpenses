package com.smdecaro.tripexpenses.navigation

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.smdecaro.tripexpenses.data.MockExpenses
import com.smdecaro.tripexpenses.ui.screens.AddExpenseScreen
import com.smdecaro.tripexpenses.ui.screens.AddExpenseUiState
import com.smdecaro.tripexpenses.ui.screens.ExpenseDetailScreen
import com.smdecaro.tripexpenses.ui.screens.ExpenseListScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(ExpenseListRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryProvider = entryProvider {
            entry<ExpenseListRoute> {
                ExpenseListScreen(
                    expenses = MockExpenses.expenses,
                    onExpenseClick = { expenseId -> backStack.add(ExpenseDetailRoute(expenseId)) },
                    onAddClick = { backStack.add(AddExpenseRoute) }
                )
            }
            entry<ExpenseDetailRoute> { route ->
                val expense = MockExpenses.expenses.firstOrNull { it.id == route.expenseId }
                expense?.let {
                    ExpenseDetailScreen(
                        expense = it,
                        onBackClick = { backStack.removeLastOrNull() }
                    )
                }
            }
            entry<AddExpenseRoute> {
                AddExpenseScreen(
                    state = AddExpenseUiState(),
                    onNameChange = {},
                    onAmountChange = {},
                    onNoteChange = {},
                    onCategoryChange = {},
                    onCurrencyChange = {},
                    onSaveClick = {},
                    modifier = Modifier.safeDrawingPadding()
                )
            }
        }
    )
}