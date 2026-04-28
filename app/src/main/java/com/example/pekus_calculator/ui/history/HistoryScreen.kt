package com.example.pekus_calculator.ui.history

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pekus_calculator.data.model.Calculation
import com.example.pekus_calculator.ui.theme.PekuscalculatorTheme
import com.example.pekus_calculator.utils.FormattingUtils

private val SMALL_CELL = 64.dp
private val MEDIUM_CELL = 104.dp
private val LARGE_CELL = 176.dp

@Composable
fun HistoryScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    HistoryContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetryClick = viewModel::loadCalculations,
        modifier = modifier
    )
}

@Composable
private fun HistoryContent(
    uiState: HistoryUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Histórico",
                style = MaterialTheme.typography.headlineMedium
            )

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar para calculadora")
            }

            when {
                uiState.isLoading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Carregando historico...")
                    }
                }

                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(onClick = onRetryClick) {
                        Text("Tentar novamente")
                    }
                }

                uiState.calculations.isEmpty() -> {
                    Text(
                        text = "Nenhum cálculo encontrado.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                else -> {
                    HistoryTable(calculations = uiState.calculations)
                }
            }
        }
    }
}

@Composable
private fun HistoryTable(calculations: List<Calculation>) {
    val horizontalScrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(horizontalScrollState)
    ) {
        HistoryRow(
            values = listOf("ID", "Valor A", "Valor B", "Operação", "Resultado", "Data"),
            isHeader = true
        )

        HorizontalDivider()

        LazyColumn {
            items(calculations) { calculation ->
                HistoryRow(
                    values = listOf(
                        calculation.id.toString(),
                        FormattingUtils.formatNumber(calculation.valorA),
                        FormattingUtils.formatNumber(calculation.valorB),
                        calculation.operacao,
                        FormattingUtils.formatNumber(calculation.resultado),
                        FormattingUtils.formatCalculationDate(calculation.dataCalculo)
                    )
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun HistoryRow(
    values: List<String>,
    isHeader: Boolean = false
) {
    Row {
        values.forEachIndexed { index, value ->
            val cellWidth = when (index) {
                0 -> SMALL_CELL
                5 -> LARGE_CELL
                else -> MEDIUM_CELL
            }
            Text(
                text = value,
                modifier = Modifier
                    .width(cellWidth)
                    .padding(8.dp),
                style = if (isHeader) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.bodyMedium
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    PekuscalculatorTheme {
        HistoryContent(
            uiState = HistoryUiState(
                calculations = listOf(
                    Calculation(
                        id = 2744,
                        valorA = 2.0,
                        valorB = 2.0,
                        operacao = "+",
                        resultado = 4.0,
                        dataCalculo = "2026-04-28T12:06:25.14"
                    )
                )
            ),
            onBackClick = {},
            onRetryClick = {}
        )
    }
}
