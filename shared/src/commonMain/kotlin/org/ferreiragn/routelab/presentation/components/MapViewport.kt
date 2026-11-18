package org.ferreiragn.routelab.presentation.components
import org.ferreiragn.routelab.presentation.state.*

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun MapViewport(state: RouteLabState, onEvent: (RouteLabEvent) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        CityMap(
            state = state,
            onEvent = onEvent,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
        MapLegend(modifier = Modifier.fillMaxWidth())
    }
}
