package com.smdecaro.tripexpenses.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object ExpenseListRoute: NavKey

@Serializable
data class ExpenseDetailRoute(val expenseId: String) : NavKey
@Serializable
data object AddExpenseRoute: NavKey