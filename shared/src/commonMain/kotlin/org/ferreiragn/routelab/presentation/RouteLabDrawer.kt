package org.ferreiragn.routelab.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RouteLabDrawer(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxHeight().width(356.dp),
        tonalElevation = 10.dp,
        shadowElevation = 18.dp,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Painel de controle", style = MaterialTheme.typography.titleLarge)
                    Text("O mapa permanece aberto atrás do painel.", style = MaterialTheme.typography.bodySmall)
                }
            }
            AlertSelector(state = state, onEvent = onEvent, modifier = Modifier.fillMaxWidth())
            AlgorithmSelector(state.algorithm, onEvent, modifier = Modifier.fillMaxWidth())
            ExecutionPanel(state = state, onEvent = onEvent)
            RouteSummary(state = state, modifier = Modifier.fillMaxWidth())
        }
    }
}
