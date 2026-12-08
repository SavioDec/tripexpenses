package com.smdecaro.tripexpenses

import android.app.Application
import com.smdecaro.tripexpenses.data.ExpenseRepository

class TripExpensesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ExpenseRepository.initialize(this)
    }
}
