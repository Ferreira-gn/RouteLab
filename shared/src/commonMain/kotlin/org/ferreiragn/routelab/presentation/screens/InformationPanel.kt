package org.ferreiragn.routelab.presentation.screens
import org.ferreiragn.routelab.presentation.state.*
import org.ferreiragn.routelab.presentation.components.*
import org.ferreiragn.routelab.application.RouteTableMode

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun InformationPanel(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Informações", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        Text("Execução atual", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onEvent(RouteLabEvent.Calculate) }, enabled = !state.running && state.selectedAlerts.isNotEmpty()) { Text("Iniciar") }
            OutlinedButton(onClick = { onEvent(RouteLabEvent.PauseExecution) }, enabled = state.running) { Text("Pausar") }
            OutlinedButton(onClick = { onEvent(RouteLabEvent.ResumeExecution) }, enabled = state.executionStatus == ExecutionStatus.PAUSED) { Text("Retomar") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onEvent(RouteLabEvent.Cancel) }, enabled = state.running) { Text("Cancelar") }
            OutlinedButton(onClick = { onEvent(RouteLabEvent.ResetExecution) }, enabled = !state.running) { Text("Reiniciar") }
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Montar tabela com Dijkstra", style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (state.activeMap.usesDirectTable) {
                            "Matriz direta; o ciclo hamiltoniano é formado pelas arestas do mapa."
                        } else if (state.routeTableMode == RouteTableMode.DIJKSTRA) {
                            "Menores caminhos viários entre as paradas."
                        } else {
                            "Somente arestas diretas entre as paradas."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.routeTableMode == RouteTableMode.DIJKSTRA,
                    onCheckedChange = { onEvent(RouteLabEvent.ToggleDijkstra) },
                    enabled = !state.running && !state.activeMap.usesDirectTable,
                )
            }
        }
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Text("Observabilidade", style = MaterialTheme.typography.titleMedium)
        val metrics = state.lastExecution
        if (metrics == null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
            ) { Text("Ainda não há uma execução concluída.", modifier = Modifier.fillMaxWidth().padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ALGORITMO EM FOCO", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(metrics.algorithm.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("${metrics.algorithm.category.title} · ${metrics.algorithm.description}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DrawerMetricCard("Nós visitados", metrics.visitedNodes.toString(), Modifier.weight(1f))
                DrawerMetricCard("Arestas passadas", metrics.traversedEdges.toString(), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DrawerMetricCard("Peso total das arestas", metrics.routeCost?.toString() ?: "Indisponível", Modifier.weight(1f))
                DrawerMetricCard("Iterações", metrics.iterations.toString(), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DrawerMetricCard("Nível de processamento", metrics.processingLevel.title, Modifier.weight(1f))
                DrawerMetricCard("Tempo total", formatExecutionDuration(metrics.elapsedNanos), Modifier.weight(1f))
            }
            Text("Peso em unidades de distância · iterações são o contador próprio do algoritmo; o nível classifica esse esforço.", style = MaterialTheme.typography.bodySmall)
            Text("Tabela: ${metrics.routeTableMode.title} · ${metrics.tspStops} pontos TSP · ${metrics.graphNodes} nós e ${metrics.graphEdges} arestas no grafo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
