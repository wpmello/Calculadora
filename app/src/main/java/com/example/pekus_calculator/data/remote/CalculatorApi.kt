package com.example.pekus_calculator.data.remote

import com.example.pekus_calculator.data.model.Calculation
import com.example.pekus_calculator.data.model.CreateCalculationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface CalculatorApi {
    @POST(ApiConfig.CALCULATOR_ENDPOINT)
    suspend fun createCalculation(
        @Query("apikey") apiKey: String,
        @Body request: CreateCalculationRequest
    ): Response<Int>

    @GET(ApiConfig.CALCULATOR_ENDPOINT)
    suspend fun getCalculations(
        @Query("apikey") apiKey: String
    ): Response<List<Calculation>>

    @DELETE(ApiConfig.CALCULATOR_ENDPOINT)
    suspend fun deleteCalculation(
        @Query("apikey") apiKey: String,
        @Query("id") id: Int
    ): Response<Unit>

    @GET(ApiConfig.CLEAR_CALCULATIONS_ENDPOINT)
    suspend fun clearCalculations(
        @Query("apikey") apiKey: String
    ): Response<Unit>
}
