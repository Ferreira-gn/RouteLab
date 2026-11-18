package org.ferreiragn.routelab.presentation.components
import org.ferreiragn.routelab.presentation.state.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RouteSummary(state: RouteLabState, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Resultado", style = MaterialTheme.typography.titleMedium)
            Text(if (state.route.isEmpty()) "Calcule uma rota para começar." else "Visitas: ${state.route.joinToString(" → ") { id -> state.nodes.first { it.id == id }.name }}")
            state.cost?.let { Text("Custo viário: $it unidades") }
            state.elapsedMillis?.let { Text("Tempo: ${it}ms") }
        }
    }
}
