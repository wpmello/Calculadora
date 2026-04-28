package com.example.pekus_calculator.data.model

data class CreateCalculationRequest(
    val id: Int = 0,
    val valorA: Double,
    val valorB: Double,
    val operacao: String,
    val resultado: Double,
    val dataCalculo: String
)