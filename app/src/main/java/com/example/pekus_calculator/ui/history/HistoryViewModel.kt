package com.example.pekus_calculator.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pekus_calculator.data.repository.CalculatorRepository
import com.example.pekus_calculator.data.repository.CalculatorRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: CalculatorRepository
) : ViewModel() {
    constructor() : this(CalculatorRepositoryImpl())

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadCalculations()
    }

    fun loadCalculations() {
        if (_uiState.value.isLoading) {
            return
        }

        _uiState.update {
            it.copy(isLoading = true, errorMessage = null)
        }

        viewModelScope.launch {
            try {
                val calculations = repository.getCalculations()
                _uiState.update {
                    it.copy(
                        calculations = calculations,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Erro ao carregar historico."
                    )
                }
            }
        }
    }

    fun requestDeleteConfirmation(id: Int) {
        if (_uiState.value.deletingCalculationId != null || _uiState.value.isClearingAll) {
            return
        }

        _uiState.update {
            it.copy(pendingDeleteCalculationId = id, errorMessage = null)
        }
    }

    fun dismissDeleteConfirmation() {
        _uiState.update {
            it.copy(pendingDeleteCalculationId = null)
        }
    }

    fun confirmDelete() {
        val id = _uiState.value.pendingDeleteCalculationId ?: return
        if (_uiState.value.deletingCalculationId != null || _uiState.value.isClearingAll) {
            return
        }

        _uiState.update {
            it.copy(
                pendingDeleteCalculationId = null,
                deletingCalculationId = id,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                repository.deleteCalculation(id)
                val calculations = repository.getCalculations()
                _uiState.update {
                    it.copy(
                        calculations = calculations,
                        deletingCalculationId = null,
                        errorMessage = null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        pendingDeleteCalculationId = null,
                        deletingCalculationId = null,
                        errorMessage = exception.message ?: "Erro ao excluir cálculo."
                    )
                }
            }
        }
    }

    fun requestClearAllConfirmation() {
        if (_uiState.value.isClearingAll || _uiState.value.deletingCalculationId != null) {
            return
        }

        _uiState.update {
            it.copy(showClearAllDialog = true, errorMessage = null)
        }
    }

    fun dismissClearAllConfirmation() {
        _uiState.update {
            it.copy(showClearAllDialog = false)
        }
    }

    fun confirmClearAll() {
        if (_uiState.value.isClearingAll || _uiState.value.deletingCalculationId != null) {
            return
        }

        _uiState.update {
            it.copy(
                showClearAllDialog = false,
                isClearingAll = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                repository.clearCalculations()
                val calculations = repository.getCalculations()
                _uiState.update {
                    it.copy(
                        calculations = calculations,
                        isClearingAll = false,
                        errorMessage = null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isClearingAll = false,
                        errorMessage = exception.message ?: "Erro ao limpar cálculos."
                    )
                }
            }
        }
    }
}