package com.smdecaro.tripexpenses.data

import com.smdecaro.tripexpenses.data.remote.RetrofitClient
import com.smdecaro.tripexpenses.domain.CurrencyOption
import java.math.BigDecimal
import java.time.LocalDate

object CurrencyRepository {
    suspend fun getCurrencies(): List<CurrencyOption> =
        RetrofitClient.api.getCurrencies().map { (code, name) -> CurrencyOption(code, name) }

    // Without a date, the latest rate is returned.
    suspend fun getExchangeRate(from: String, to: String, date: LocalDate? = null): BigDecimal? {
        if (from == to) return BigDecimal.ONE

        val response = if (date == null) {
            RetrofitClient.api.getLatestRate(base = from, symbols = to)
        } else {
            RetrofitClient.api.getRateOn(date = date.toString(), base = from, symbols = to)
        }
        return response.rates[to]?.let { BigDecimal.valueOf(it) }
    }
}