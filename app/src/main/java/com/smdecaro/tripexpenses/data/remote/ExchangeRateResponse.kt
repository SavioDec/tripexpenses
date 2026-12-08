package com.smdecaro.tripexpenses.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class ExchangeRateResponse(
    val rates: Map<String, Double>
)
