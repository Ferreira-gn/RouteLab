package org.ferreiragn.routelab.presentation.components
import org.ferreiragn.routelab.presentation.state.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun DrawerNavigation(selected: DrawerPanel, onSelect: (DrawerPanel) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(18.dp)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        DrawerPanel.entries.forEach { panel ->
            TextButton(onClick = { onSelect(panel) }, modifier = Modifier.weight(1f).background(if (panel == selected) MaterialTheme.colorScheme.primary.copy(alpha = .18f) else Color.Transparent, RoundedCornerShape(14.dp))) {
                Text("${panel.glyph}  ${panel.title}", color = if (panel == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
