package org.ferreiragn.routelab.presentation.screens
import org.ferreiragn.routelab.presentation.state.*

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun RouteLabRoute() {
    val scope = rememberCoroutineScope()
    val holder = remember(scope) { RouteLabStateHolder(scope) }
    val state by holder.state.collectAsState()
    RouteLabScreen(state = state, onEvent = holder::onEvent)
}
