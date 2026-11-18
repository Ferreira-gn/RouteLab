package org.ferreiragn.routelab.presentation.screens
import org.ferreiragn.routelab.presentation.state.*
import org.ferreiragn.routelab.presentation.components.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import org.ferreiragn.routelab.application.AlgorithmOption
import org.ferreiragn.routelab.application.AlgorithmCategory

@Composable
fun AlgorithmsPanel(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Algoritmos", style = MaterialTheme.typography.headlineSmall)
        Text("Selecione uma estratégia; a troca não inicia uma execução.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AlgorithmCategory.entries.forEach { category ->
            Text(category.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            val options = AlgorithmOption.entries.filter { it.category == category }
            if (options.isEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(18.dp)) {
                    Text("Nenhum algoritmo disponível nesta categoria.", Modifier.padding(14.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else options.forEach { option ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = option != state.algorithm) { onEvent(RouteLabEvent.SelectAlgorithm(option)) },
                    colors = CardDefaults.cardColors(containerColor = if (option == state.algorithm) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(option.title, style = MaterialTheme.typography.titleMedium)
                        Text("${option.category.title} · ${option.complexity}", color = MaterialTheme.colorScheme.primary)
                        Text(option.description, style = MaterialTheme.typography.bodySmall)
                        if (option == state.algorithm) {
                            Text("Em uso", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        Text("Fixo indica uma estratégia determinística disponível no laboratório; não é sinônimo de ótimo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
