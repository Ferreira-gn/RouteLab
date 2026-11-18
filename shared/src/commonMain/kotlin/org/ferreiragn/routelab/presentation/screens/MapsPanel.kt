package org.ferreiragn.routelab.presentation.screens
import org.ferreiragn.routelab.presentation.state.*
import org.ferreiragn.routelab.presentation.components.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MapsPanel(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Mapas", style = MaterialTheme.typography.headlineSmall)
        Text("Escolha uma instância para visualizar e calcular a rota.", style = MaterialTheme.typography.bodyMedium)
        MapOption.entries.forEach { map ->
            val selected = map == state.activeMap
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !state.running && !selected) { onEvent(RouteLabEvent.SelectMap(map)) },
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                ),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(map.title, style = MaterialTheme.typography.titleMedium)
                        Text(if (selected) "SELECIONADO" else "ABRIR", style = MaterialTheme.typography.labelMedium)
                    }
                    Text(map.subtitle, style = MaterialTheme.typography.bodySmall)
                    if (selected) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DrawerMetricCard("Nós", state.nodes.size.toString(), Modifier.weight(1f))
                            DrawerMetricCard("Arestas", state.edges.size.toString(), Modifier.weight(1f))
                        }
                        Text("Grafo não direcionado · pesos em unidades de distância", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Text(
            if (state.running) "A troca fica bloqueada durante a execução." else "Os mapas são sintéticos e não representam a geografia real.",
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
