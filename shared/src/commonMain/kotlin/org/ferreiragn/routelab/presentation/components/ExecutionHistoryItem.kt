package org.ferreiragn.routelab.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.ferreiragn.routelab.presentation.state.ExecutionMetricsUiState
import org.ferreiragn.routelab.presentation.state.ExecutionStatus

@Composable
fun ExecutionHistoryItem(
    execution: ExecutionMetricsUiState,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Execução #${execution.id}", style = MaterialTheme.typography.titleSmall)
                Text(
                    execution.status.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor(execution.status),
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DrawerMetricCard("Mapa", execution.map.title, Modifier.weight(1f))
                DrawerMetricCard("Algoritmo", execution.algorithm.title, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DrawerMetricCard("Tempo", formatExecutionDuration(execution.elapsedNanos), Modifier.weight(1f))
                DrawerMetricCard("Iterações", execution.iterations.toString(), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DrawerMetricCard("Complexidade", execution.algorithm.complexity, Modifier.weight(1f))
                DrawerMetricCard("Alertas", execution.selectedAlerts.size.toString(), Modifier.weight(1f))
            }
            if (expanded) {
                Text("Detalhes da execução", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerMetricCard("Categoria", execution.algorithm.category.title, Modifier.weight(1f))
                    DrawerMetricCard("Tabela", execution.routeTableMode.title, Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerMetricCard("Nós visitados", execution.visitedNodes.toString(), Modifier.weight(1f))
                    DrawerMetricCard("Arestas passadas", execution.traversedEdges.toString(), Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerMetricCard("Peso total", execution.routeCost?.toString() ?: "Indisponível", Modifier.weight(1f))
                    DrawerMetricCard("Nível de processamento", execution.processingLevel.title, Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerMetricCard("Nós do grafo", execution.graphNodes.toString(), Modifier.weight(1f))
                    DrawerMetricCard("Arestas do grafo", execution.graphEdges.toString(), Modifier.weight(1f))
                }
                execution.message?.let {
                    DrawerMetricCard("Mensagem", it, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun statusColor(status: ExecutionStatus) = when (status) {
    ExecutionStatus.COMPLETED -> MaterialTheme.colorScheme.primary
    ExecutionStatus.FAILED -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

private val ExecutionStatus.title: String
    get() = when (this) {
        ExecutionStatus.COMPLETED -> "Concluída"
        ExecutionStatus.FAILED -> "Falhou"
        ExecutionStatus.CANCELLED -> "Cancelada"
        ExecutionStatus.PAUSED -> "Pausada"
        ExecutionStatus.RUNNING -> "Em execução"
        ExecutionStatus.IDLE -> "Inativa"
    }
