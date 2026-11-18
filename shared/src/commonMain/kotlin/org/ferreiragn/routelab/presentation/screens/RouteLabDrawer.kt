package org.ferreiragn.routelab.presentation.screens
import org.ferreiragn.routelab.presentation.state.*
import org.ferreiragn.routelab.presentation.components.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RouteLabDrawer(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxHeight().widthIn(min = 320.dp, max = 430.dp), tonalElevation = 12.dp, shadowElevation = 24.dp, color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            DrawerHeader(onClose = { onEvent(RouteLabEvent.CloseDrawer) })
            DrawerNavigation(selected = state.drawerPanel, onSelect = { onEvent(RouteLabEvent.SelectDrawerPanel(it)) })
            when (state.drawerPanel) {
                DrawerPanel.INFORMATION -> InformationPanel(state, onEvent)
                DrawerPanel.MAPS -> MapsPanel(state, onEvent)
                DrawerPanel.ALGORITHMS -> AlgorithmsPanel(state, onEvent)
            }
        }
    }
}
