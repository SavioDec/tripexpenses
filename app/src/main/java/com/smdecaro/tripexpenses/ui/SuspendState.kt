package com.smdecaro.tripexpenses.ui

sealed interface SuspendState<out T> {
    data object Loading : SuspendState<Nothing>
    data object Error : SuspendState<Nothing>
    data class Success<T>(val data: T) : SuspendState<T>
}