package com.example.pekus_calculator.data.model

data class Calculation(
    val id: Int,
    val valorA: Double,
    val valorB: Double,
    val operacao: String,
    val resultado: Double,
    val dataCalculo: String
)
