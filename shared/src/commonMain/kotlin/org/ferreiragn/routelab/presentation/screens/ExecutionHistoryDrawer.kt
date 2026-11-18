package org.ferreiragn.routelab.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.ferreiragn.routelab.presentation.components.DrawerHeader
import org.ferreiragn.routelab.presentation.components.ExecutionHistoryItem
import org.ferreiragn.routelab.presentation.state.ExecutionMetricsUiState

@Composable
fun ExecutionHistoryDrawer(
    executions: List<ExecutionMetricsUiState>,
    onClose: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandedExecutionId by remember { mutableStateOf<Long?>(null) }

    Surface(
        modifier = modifier.fillMaxHeight().widthIn(min = 320.dp, max = 430.dp),
        tonalElevation = 12.dp,
        shadowElevation = 24.dp,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            DrawerHeader(
                onClose = onClose,
                title = "Histórico de execuções",
                subtitle = "Consulte os dados das rotas calculadas.",
            )
            OutlinedButton(
                onClick = onClear,
                enabled = executions.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Limpar histórico")
            }
            if (executions.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Nenhuma execução registrada.", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Os resultados aparecerão aqui depois que um algoritmo concluir uma execução.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(executions.asReversed(), key = { it.id }) { execution ->
                        ExecutionHistoryItem(
                            execution = execution,
                            expanded = execution.id == expandedExecutionId,
                            onClick = {
                                expandedExecutionId = if (execution.id == expandedExecutionId) null else execution.id
                            },
                        )
                    }
                }
            }
        }
    }
}
