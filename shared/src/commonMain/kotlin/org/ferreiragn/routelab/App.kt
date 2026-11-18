package org.ferreiragn.routelab

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.ferreiragn.routelab.presentation.screens.FullscreenRequiredPage
import org.ferreiragn.routelab.presentation.screens.RouteLabRoute

@Composable
@Preview
fun App(isFullscreen: Boolean = true, onRequestFullscreen: () -> Unit = {}) {
    MaterialTheme {
        if (isFullscreen) RouteLabRoute()
        else FullscreenRequiredPage(onRequestFullscreen)
    }
}
