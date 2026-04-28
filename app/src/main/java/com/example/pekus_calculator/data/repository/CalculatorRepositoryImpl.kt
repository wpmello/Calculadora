package com.example.pekus_calculator.data.repository

import com.example.pekus_calculator.data.model.Calculation
import com.example.pekus_calculator.data.model.CreateCalculationRequest
import com.example.pekus_calculator.data.remote.ApiConfig
import com.example.pekus_calculator.data.remote.CalculatorApi
import com.example.pekus_calculator.data.remote.RetrofitClient
import retrofit2.Response

class CalculatorRepositoryImpl(
    private val api: CalculatorApi = RetrofitClient.calculatorApi
) : CalculatorRepository {
    override suspend fun createCalculation(request: CreateCalculationRequest): Calculation {
        return api.createCalculation(ApiConfig.API_KEY, request).bodyOrThrow()
    }

    override suspend fun getCalculations(): List<Calculation> {
        return api.getCalculations(ApiConfig.API_KEY).bodyOrThrow()
    }

    override suspend fun deleteCalculation(id: Int) {
        val response = api.deleteCalculation(ApiConfig.API_KEY, id)
        if (!response.isSuccessful) {
            throw IllegalStateException("Erro ao excluir calculo: HTTP ${response.code()}")
        }
    }

    private fun <T> Response<T>.bodyOrThrow(): T {
        if (!isSuccessful) {
            throw IllegalStateException("Erro na API: HTTP ${code()}")
        }

        return body() ?: throw IllegalStateException("Resposta vazia da API")
    }
}
