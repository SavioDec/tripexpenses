package com.smdecaro.tripexpenses.navigation

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.smdecaro.tripexpenses.ui.screens.AddExpenseScreen
import com.smdecaro.tripexpenses.ui.screens.ExpenseDetailScreen
import com.smdecaro.tripexpenses.ui.screens.ExpenseListScreen
import com.smdecaro.tripexpenses.ui.viewmodels.AddExpenseViewModel
import com.smdecaro.tripexpenses.ui.viewmodels.ExpensesViewModel
import com.smdecaro.tripexpenses.ui.viewmodels.HomeCurrencyViewModel
import androidx.compose.runtime.LaunchedEffect
import com.smdecaro.tripexpenses.ui.SuspendState

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(ExpenseListRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<ExpenseListRoute> {
                val viewModel: ExpensesViewModel = viewModel()
                val expenses by viewModel.expenses.collectAsStateWithLifecycle()

                val homeCurrencyViewModel: HomeCurrencyViewModel = viewModel()
                val homeCurrency by homeCurrencyViewModel.uiState.collectAsStateWithLifecycle()

                ExpenseListScreen(
                    expenses = expenses,
                    homeCurrency = homeCurrency,
                    onHomeCurrencyChange = homeCurrencyViewModel::onHomeCurrencyChange,
                    onRetryCurrenciesClick = homeCurrencyViewModel::loadCurrencies,
                    onExpenseClick = { expenseId -> backStack.add(ExpenseDetailRoute(expenseId)) },
                    onAddClick = { backStack.add(AddExpenseRoute) }
                )
            }
            entry<ExpenseDetailRoute> { route ->
                val viewModel: ExpensesViewModel = viewModel()
                val expenses by viewModel.expenses.collectAsStateWithLifecycle()
                val expense = (expenses as? SuspendState.Success)?.data
                    ?.firstOrNull { it.id == route.expenseId }
                expense?.let {
                    ExpenseDetailScreen(
                        expense = it,
                        onBackClick = { backStack.removeLastOrNull() },
                        onDeleteClick = {
                            viewModel.delete(it.id)
                            backStack.removeLastOrNull()
                        }
                    )
                }
            }
            entry<AddExpenseRoute> {
                val viewModel: AddExpenseViewModel = viewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                if (state.saveState is SuspendState.Success) {
                    LaunchedEffect(Unit) { backStack.removeLastOrNull() }
                }

                AddExpenseScreen(
                    state = state,
                    onNameChange = viewModel::onNameChange,
                    onAmountChange = viewModel::onAmountChange,
                    onNoteChange = viewModel::onNoteChange,
                    onCategoryChange = viewModel::onCategoryChange,
                    onCurrencyChange = viewModel::onCurrencyChange,
                    onRetryClick = viewModel::loadCurrencies,
                    onSaveClick = viewModel::save,
                    modifier = Modifier.safeDrawingPadding()
                )
            }
        }
    )
}