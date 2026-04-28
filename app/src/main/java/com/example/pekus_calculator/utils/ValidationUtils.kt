package com.example.pekus_calculator.utils

object ValidationUtils {
    private val validNumberRegex = Regex("^-?\\d+([,.]\\d+)?$")
    private val validOperations = setOf("+", "-", "*", "/")

    fun validateValueA(value: String): String? {
        return validateNumber(value, "Valor A")
    }

    fun validateValueB(value: String): String? {
        return validateNumber(value, "Valor B")
    }

    fun validateOperation(operation: String): String? {
        return if (operation in validOperations) {
            null
        } else {
            "Operação deve ser +, -, * ou /."
        }
    }

    fun validateDivisionByZero(operation: String, valueB: Double): String? {
        return if (operation == "/" && valueB == 0.0) {
            "Divisão por zero não permitida."
        } else {
            null
        }
    }

    private fun validateNumber(value: String, fieldName: String): String? {
        val trimmedValue = value.trim()

        if (trimmedValue.isEmpty()) {
            return "$fieldName não pode estar vazio."
        }

        if (trimmedValue.any { it.isLetter() }) {
            return "$fieldName não pode conter letras."
        }

        if (!validNumberRegex.matches(trimmedValue)) {
            return "$fieldName contém caracteres inválidos."
        }

        return null
    }
}