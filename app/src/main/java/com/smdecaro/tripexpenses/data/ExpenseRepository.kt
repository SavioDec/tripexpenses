package com.smdecaro.tripexpenses.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.smdecaro.tripexpenses.data.local.ExpenseDto
import com.smdecaro.tripexpenses.data.local.toDomain
import com.smdecaro.tripexpenses.data.local.toDto
import com.smdecaro.tripexpenses.domain.Expense
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "expenses")
private val expensesKey = stringPreferencesKey("expenses")

object ExpenseRepository {
    private lateinit var dataStore: DataStore<Preferences>

    fun initialize(context: Context) {
        dataStore = context.dataStore
    }

    val expenses: Flow<List<Expense>>
        get() = dataStore.data.map { preferences -> decode(preferences[expensesKey]) }

    suspend fun add(expense: Expense) {
        save { it + expense }
    }

    suspend fun delete(expenseId: String) {
        save { expenses -> expenses.filterNot { it.id == expenseId } }
    }

    // NonCancellable: leaving the screen must not interrupt the writing.
    private suspend fun save(change: (List<Expense>) -> List<Expense>) {
        withContext(NonCancellable) {
            dataStore.edit { preferences ->
                val updated = change(decode(preferences[expensesKey]))
                preferences[expensesKey] = Json.encodeToString(updated.map { it.toDto() })
            }
        }
    }

    private fun decode(json: String?): List<Expense> =
        json?.let { Json.decodeFromString<List<ExpenseDto>>(it).map { dto -> dto.toDomain() } }
            ?: emptyList()
}
