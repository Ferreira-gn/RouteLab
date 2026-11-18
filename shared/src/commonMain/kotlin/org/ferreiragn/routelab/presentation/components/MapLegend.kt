package org.ferreiragn.routelab.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MapLegend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("● Base", style = MaterialTheme.typography.labelMedium)
        Text("● Alerta selecionado", style = MaterialTheme.typography.labelMedium)
        Text("━ Avenida", style = MaterialTheme.typography.labelMedium)
        Text("→ Sentido da rota", style = MaterialTheme.typography.labelMedium)
    }
}
