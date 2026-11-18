package org.ferreiragn.routelab.presentation.components
import org.ferreiragn.routelab.presentation.state.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExecutionPanel(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Execução", style = MaterialTheme.typography.titleMedium)
            Text("${state.selectedAlerts.size} alertas selecionados")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onEvent(RouteLabEvent.Calculate) },
                    enabled = !state.running && state.selectedAlerts.isNotEmpty(),
                ) {
                    Text("Calcular rota")
                }
                if (state.running) {
                    OutlinedButton(onClick = { onEvent(RouteLabEvent.Cancel) }) { Text("Cancelar") }
                }
            }
            if (state.running) CircularProgressIndicator()
            state.message?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
