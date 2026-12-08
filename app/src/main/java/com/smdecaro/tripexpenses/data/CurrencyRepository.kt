package com.smdecaro.tripexpenses.data

import com.smdecaro.tripexpenses.data.remote.RetrofitClient
import com.smdecaro.tripexpenses.domain.CurrencyOption
import java.math.BigDecimal

object CurrencyRepository {
    suspend fun getCurrencies(): List<CurrencyOption> =
        RetrofitClient.api.getCurrencies().map { (code, name) -> CurrencyOption(code, name) }

    suspend fun getExchangeRate(from: String, to: String): BigDecimal? {
        if (from == to) return BigDecimal.ONE

        val response = RetrofitClient.api.getLatestRate(base = from, symbols = to)
        return response.rates[to]?.let { BigDecimal.valueOf(it) }
    }
}