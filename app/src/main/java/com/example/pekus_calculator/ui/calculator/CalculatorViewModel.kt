package com.example.pekus_calculator.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pekus_calculator.data.model.CreateCalculationRequest
import com.example.pekus_calculator.data.repository.CalculatorRepository
import com.example.pekus_calculator.data.repository.CalculatorRepositoryImpl
import com.example.pekus_calculator.utils.CalculatorUtils
import com.example.pekus_calculator.utils.ValidationUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalculatorViewModel(
    private val repository: CalculatorRepository
) : ViewModel() {
    constructor() : this(CalculatorRepositoryImpl())

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onValueAChange(value: String) {
        _uiState.update {
            it.copy(
                valueA = value,
                valueAError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onValueBChange(value: String) {
        _uiState.update {
            it.copy(
                valueB = value,
                valueBError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onOperationClick(operation: String) {
        if (_uiState.value.isLoading) {
            return
        }

        val currentState = _uiState.value
        val valueAError = ValidationUtils.validateValueA(currentState.valueA)
        val valueBError = ValidationUtils.validateValueB(currentState.valueB)
        val operationError = ValidationUtils.validateOperation(operation)

        if (valueAError != null || valueBError != null || operationError != null) {
            _uiState.update {
                it.copy(
                    selectedOperation = operation,
                    valueAError = valueAError,
                    valueBError = valueBError,
                    operationError = operationError,
                    errorMessage = valueAError ?: valueBError ?: operationError,
                    successMessage = null
                )
            }
            return
        }

        val valueA = CalculatorUtils.parseValue(currentState.valueA)
        val valueB = CalculatorUtils.parseValue(currentState.valueB)

        if (valueA == null || valueB == null) {
            _uiState.update {
                it.copy(
                    valueAError = if (valueA == null) "Valor A contám caracteres inválidos." else null,
                    valueBError = if (valueB == null) "Valor B contám caracteres inválidos." else null,
                    errorMessage = "Informe valores numáricos válidos.",
                    successMessage = null
                )
            }
            return
        }

        val divisionError = ValidationUtils.validateDivisionByZero(operation, valueB)
        if (divisionError != null) {
            _uiState.update {
                it.copy(
                    selectedOperation = operation,
                    operationError = divisionError,
                    errorMessage = divisionError,
                    successMessage = null
                )
            }
            return
        }

        val result = CalculatorUtils.calculateResult(valueA, valueB, operation)
        val request = CreateCalculationRequest(
            valorA = valueA,
            valorB = valueB,
            operacao = operation,
            resultado = result,
            dataCalculo = createIsoDate()
        )

        _uiState.update {
            it.copy(
                selectedOperation = operation,
                result = result,
                isLoading = true,
                valueAError = null,
                valueBError = null,
                operationError = null,
                errorMessage = null,
                successMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val savedCalculationId = repository.createCalculation(request)
                _uiState.update {
                    it.copy(
                        valueA = "",
                        valueB = "",
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Dados armazenados com sucesso, ID de Armazenamento $savedCalculationId"
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Erro ao salvar calculo.",
                        successMessage = null
                    )
                }
            }
        }
    }

    private fun createIsoDate(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date())
    }
}