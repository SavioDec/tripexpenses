package com.smdecaro.tripexpenses.data

import com.smdecaro.tripexpenses.data.remote.RetrofitClient
import com.smdecaro.tripexpenses.domain.CurrencyOption

object CurrencyRepository {
    suspend fun getCurrencies(): List<CurrencyOption> =
        RetrofitClient.api.getCurrencies().map { (code, name) ->
            CurrencyOption(code, name)
        }
}