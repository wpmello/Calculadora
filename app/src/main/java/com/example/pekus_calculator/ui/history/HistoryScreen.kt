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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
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
        onDeleteClick = viewModel::requestDeleteConfirmation,
        onConfirmDeleteClick = viewModel::confirmDelete,
        onCancelDeleteClick = viewModel::dismissDeleteConfirmation,
        onClearAllClick = viewModel::requestClearAllConfirmation,
        onConfirmClearAllClick = viewModel::confirmClearAll,
        onCancelClearAllClick = viewModel::dismissClearAllConfirmation,
        modifier = modifier
    )
}

@Composable
private fun HistoryContent(
    uiState: HistoryUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onDeleteClick: (Int) -> Unit,
    onConfirmDeleteClick: () -> Unit,
    onCancelDeleteClick: () -> Unit,
    onClearAllClick: () -> Unit,
    onConfirmClearAllClick: () -> Unit,
    onCancelClearAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    uiState.pendingDeleteCalculationId?.let { calculationId ->
        AlertDialog(
            onDismissRequest = onCancelDeleteClick,
            title = {
                Text("Confirmar exclusão")
            },
            text = {
                Text("Deseja excluir o calculo ID $calculationId?")
            },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteClick) {
                    Text("Sim")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelDeleteClick) {
                    Text("Não")
                }
            }
        )
    }

    if (uiState.showClearAllDialog) {
        AlertDialog(
            onDismissRequest = onCancelClearAllClick,
            title = {
                Text("Limpar todos os cálculos?")
            },
            text = {
                Text("Todos os cálculos armazenados serão apagados. Deseja continuar?")
            },
            confirmButton = {
                TextButton(onClick = onConfirmClearAllClick) {
                    Text("Sim")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelClearAllClick) {
                    Text("Cancelar")
                }
            }
        )
    }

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

            Button(
                onClick = onClearAllClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonColors(
                    contentColor = MaterialTheme.colorScheme.onError,
                    containerColor = MaterialTheme.colorScheme.error,
                    disabledContentColor = MaterialTheme.colorScheme.onError,
                    disabledContainerColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                enabled = !uiState.isLoading &&
                    !uiState.isClearingAll &&
                    uiState.deletingCalculationId == null &&
                    uiState.calculations.isNotEmpty()
            ) {
                Text(if (uiState.isClearingAll) "Limpando..." else "Limpar todos")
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

                uiState.errorMessage != null && uiState.calculations.isEmpty() -> {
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
                    uiState.errorMessage?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    HistoryTable(
                        calculations = uiState.calculations,
                        deletingCalculationId = uiState.deletingCalculationId,
                        onDeleteClick = onDeleteClick,
                        isClearingAll = uiState.isClearingAll,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryTable(
    calculations: List<Calculation>,
    deletingCalculationId: Int?,
    onDeleteClick: (Int) -> Unit,
    isClearingAll: Boolean,
    modifier: Modifier = Modifier
) {
    val horizontalScrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(horizontalScrollState)
    ) {
        HistoryRow(
            values = listOf("ID", "Valor A", "Valor B", "Operação", "Resultado", "Data", "Ação")
        )

        HorizontalDivider()

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(calculations) { calculation ->
                HistoryCalculationRow(
                    calculation = calculation,
                    isDeleting = deletingCalculationId == calculation.id,
                    isDeleteEnabled = deletingCalculationId == null && !isClearingAll,
                    onDeleteClick = onDeleteClick
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun HistoryCalculationRow(
    calculation: Calculation,
    isDeleting: Boolean,
    isDeleteEnabled: Boolean,
    onDeleteClick: (Int) -> Unit
) {
    Row {
        HistoryCell(text = calculation.id.toString(), width = SMALL_CELL)
        HistoryCell(text = FormattingUtils.formatNumber(calculation.valorA), width = MEDIUM_CELL)
        HistoryCell(text = FormattingUtils.formatNumber(calculation.valorB), width = MEDIUM_CELL)
        HistoryCell(text = calculation.operacao, width = MEDIUM_CELL)
        HistoryCell(text = FormattingUtils.formatNumber(calculation.resultado), width = MEDIUM_CELL)
        HistoryCell(text = FormattingUtils.formatCalculationDate(calculation.dataCalculo), width = LARGE_CELL)
        Button(
            onClick = { onDeleteClick(calculation.id) },
            modifier = Modifier
                .width(MEDIUM_CELL)
                .padding(6.dp),
            colors = ButtonColors(
                contentColor = MaterialTheme.colorScheme.onError,
                containerColor = MaterialTheme.colorScheme.error,
                disabledContentColor = MaterialTheme.colorScheme.onError,
                disabledContainerColor = MaterialTheme.colorScheme.onErrorContainer
            ),
            enabled = isDeleteEnabled
        ) {
            Text(if (isDeleting) "Excluindo" else "Excluir")
        }
    }
}

@Composable
private fun HistoryRow(values: List<String>) {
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
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
private fun HistoryCell(
    text: String,
    width: Dp
) {
    Text(
        text = text,
        modifier = Modifier
            .width(width)
            .padding(8.dp),
        style = MaterialTheme.typography.bodyMedium
    )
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
            onRetryClick = {},
            onDeleteClick = {},
            onConfirmDeleteClick = {},
            onCancelDeleteClick = {},
            onClearAllClick = {},
            onConfirmClearAllClick = {},
            onCancelClearAllClick = {}
        )
    }
}
