package com.smdecaro.tripexpenses.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface FrankfurterApi {

    @GET("v1/currencies")
    suspend fun getCurrencies(): Map<String, String>

    @GET("v1/latest")
    suspend fun getLatestRate(
        @Query("base") base: String,
        @Query("symbols") symbols: String
    ): ExchangeRateResponse

    @GET("v1/{date}")
    suspend fun getRateOn(
        @Path("date") date: String,
        @Query("base") base: String,
        @Query("symbols") symbols: String
    ): ExchangeRateResponse

}