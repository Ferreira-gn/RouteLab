package org.ferreiragn.routelab.presentation.components
import org.ferreiragn.routelab.presentation.state.*

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.ferreiragn.routelab.application.AlgorithmOption

@Composable
fun AlgorithmSelector(selected: AlgorithmOption, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Algoritmo", style = MaterialTheme.typography.titleMedium)
            AlgorithmOption.entries.forEach { option ->
                OutlinedButton(onClick = { onEvent(RouteLabEvent.SelectAlgorithm(option)) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (option == selected) "● ${option.title}" else option.title)
                }
            }
            Text(selected.description, style = MaterialTheme.typography.bodySmall)
        }
    }
}
