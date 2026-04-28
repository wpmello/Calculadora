package com.example.pekus_calculator.utils

import java.text.SimpleDateFormat
import java.util.Locale

object FormattingUtils {
    private val inputDatePatterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss"
    )

    fun formatNumber(value: Double): String {
        return String.format(Locale.US, "%.2f", value)
    }

    fun formatCalculationDate(dataCalculo: String): String {
        val trimmedDate = dataCalculo.trim()
        if (trimmedDate.isEmpty()) {
            return ""
        }

        val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.US)

        inputDatePatterns.forEach { pattern ->
            val inputFormat = SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
            }
            val parsedDate = runCatching { inputFormat.parse(trimmedDate) }.getOrNull()
            if (parsedDate != null) {
                return outputFormat.format(parsedDate)
            }
        }

        return dataCalculo
    }
}
