package com.example.pekus_calculator.ui.calculator

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pekus_calculator.ui.theme.PekuscalculatorTheme
import com.example.pekus_calculator.utils.FormattingUtils

@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier,
    onHistoryClick: () -> Unit = {},
    viewModel: CalculatorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    CalculatorContent(
        uiState = uiState,
        onValueAChange = viewModel::onValueAChange,
        onValueBChange = viewModel::onValueBChange,
        onOperationClick = viewModel::onOperationClick,
        onHistoryClick = onHistoryClick,
        modifier = modifier
    )
}

@Composable
private fun CalculatorContent(
    uiState: CalculatorUiState,
    onValueAChange: (String) -> Unit,
    onValueBChange: (String) -> Unit,
    onOperationClick: (String) -> Unit,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val operations = listOf("+", "-", "*", "/")

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Calculadora Pekus",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = uiState.valueA,
                onValueChange = onValueAChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Valor A") },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.valueAError != null,
                supportingText = uiState.valueAError?.let { error ->
                    { Text(error) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            OutlinedTextField(
                value = uiState.valueB,
                onValueChange = onValueBChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Valor B") },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.valueBError != null,
                supportingText = uiState.valueBError?.let { error ->
                    { Text(error) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Operação",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    operations.forEach { operation ->
                        Button(
                            onClick = { onOperationClick(operation) },
                            modifier = Modifier.weight(1f),
                            enabled = !uiState.isLoading
                        ) {
                            Text(operation)
                        }
                    }
                }

                uiState.operationError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            uiState.result?.let { result ->
                Text(
                    text = "Resultado: ${FormattingUtils.formatNumber(result)}",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (uiState.isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Text("Salvando...")
                }
            }

            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                Log.i("Error_Message", message)
            }

            uiState.successMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onHistoryClick,
                modifier = Modifier.padding(top = 100.dp).fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                Text("Ver histórico")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorContentPreview() {
    PekuscalculatorTheme {
        CalculatorContent(
            uiState = CalculatorUiState(valueA = "10", valueB = "2", result = 12.0),
            onValueAChange = {},
            onValueBChange = {},
            onOperationClick = {},
            onHistoryClick = {}
        )
    }
}