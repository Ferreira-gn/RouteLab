package org.ferreiragn.routelab.presentation.screens
import org.ferreiragn.routelab.presentation.state.*
import org.ferreiragn.routelab.presentation.components.*

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RouteLabScreen(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    val palette = darkColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFFC5A8FF),
        secondary = androidx.compose.ui.graphics.Color(0xFFFFA45B),
        background = androidx.compose.ui.graphics.Color(0xFF17151E),
        surface = androidx.compose.ui.graphics.Color(0xFF24212D),
        surfaceVariant = androidx.compose.ui.graphics.Color(0xFF342F40),
    )
    MaterialTheme(colorScheme = palette) {
        Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).onPreviewKeyEvent { event ->
            if (event.key == Key.Escape && event.type == KeyEventType.KeyUp && state.drawerOpen) {
                onEvent(RouteLabEvent.CloseDrawer)
                true
            } else false
        }) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
            ) {
                RouteLabHeader()
                MapViewport(state = state, onEvent = onEvent, modifier = Modifier.weight(1f))
            }
            if (state.drawerOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.22f))
                        .pointerInput(Unit) { detectTapGestures { onEvent(RouteLabEvent.CloseDrawer) } },
                )
            }
            AnimatedVisibility(
                visible = state.drawerOpen,
                modifier = Modifier.align(Alignment.CenterEnd).padding(top = 16.dp, bottom = 16.dp, end = 16.dp),
                enter = slideInHorizontally { it } + fadeIn(),
                exit = slideOutHorizontally { it } + fadeOut(),
            ) {
                RouteLabDrawer(state = state, onEvent = onEvent)
            }
            if (!state.drawerOpen) {
                FloatingActionButton(
                    onClick = { onEvent(RouteLabEvent.ToggleDrawer) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text("☰", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
