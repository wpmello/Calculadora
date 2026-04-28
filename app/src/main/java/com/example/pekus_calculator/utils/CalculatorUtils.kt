package com.example.pekus_calculator.utils

object CalculatorUtils {
    private val validNumberRegex = Regex("^-?\\d+([,.]\\d+)?$")

    fun parseValue(text: String): Double? {
        val trimmedValue = text.trim()
        if (!validNumberRegex.matches(trimmedValue)) {
            return null
        }

        return trimmedValue.replace(',', '.').toDoubleOrNull()
    }

    fun calculateResult(valueA: Double, valueB: Double, operation: String): Double {
        return when (operation) {
            "+" -> valueA + valueB
            "-" -> valueA - valueB
            "*" -> valueA * valueB
            "/" -> {
                if (valueB == 0.0) {
                    throw IllegalArgumentException("Divisão por zero não permitida.")
                }
                valueA / valueB
            }
            else -> throw IllegalArgumentException("Operação inválida.")
        }
    }
}