package com.example.pekus_calculator.data.repository

import com.example.pekus_calculator.data.model.Calculation
import com.example.pekus_calculator.data.model.CreateCalculationRequest

interface CalculatorRepository {
    suspend fun createCalculation(request: CreateCalculationRequest): Int

    suspend fun getCalculations(): List<Calculation>

    suspend fun deleteCalculation(id: Int)

    suspend fun clearCalculations()
}
