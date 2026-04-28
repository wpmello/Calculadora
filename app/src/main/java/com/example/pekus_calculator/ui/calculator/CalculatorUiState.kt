package com.example.pekus_calculator.ui.calculator

data class CalculatorUiState(
    val valueA: String = "",
    val valueB: String = "",
    val selectedOperation: String? = null,
    val result: Double? = null,
    val isLoading: Boolean = false,
    val valueAError: String? = null,
    val valueBError: String? = null,
    val operationError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)