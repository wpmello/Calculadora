package com.example.pekus_calculator.ui.history

import com.example.pekus_calculator.data.model.Calculation

data class HistoryUiState(
    val calculations: List<Calculation> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)