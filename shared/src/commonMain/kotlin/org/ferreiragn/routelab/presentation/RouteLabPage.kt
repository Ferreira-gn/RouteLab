package org.ferreiragn.routelab.presentation

import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp

@Composable
fun RouteLabPage(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    MaterialTheme {
        Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                Text("RouteLab", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                Text("Laboratório de rotas do Homem-Aranha", style = MaterialTheme.typography.titleMedium)
                CityMap(state = state, onEvent = onEvent, modifier = Modifier.weight(1f).fillMaxSize())
            }
            AnimatedVisibility(
                visible = state.drawerOpen,
                modifier = Modifier.align(Alignment.CenterEnd).padding(top = 16.dp, bottom = 16.dp, end = 16.dp),
                enter = slideInHorizontally { it } + fadeIn(),
                exit = slideOutHorizontally { it } + fadeOut(),
            ) {
                RouteLabDrawer(state = state, onEvent = onEvent)
            }
            FloatingActionButton(
                onClick = { onEvent(RouteLabEvent.ToggleDrawer) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Text(if (state.drawerOpen) "×" else "☰", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
