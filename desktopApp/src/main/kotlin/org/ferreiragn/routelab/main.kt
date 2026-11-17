package org.ferreiragn.routelab

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.window.application

fun main() = application {
    val windowState = rememberWindowState(placement = WindowPlacement.Fullscreen)
    Window(
        state = windowState,
        onCloseRequest = ::exitApplication,
        title = "RouteLab",
    ) {
        App(
            isFullscreen = windowState.placement == WindowPlacement.Fullscreen,
            onRequestFullscreen = { windowState.placement = WindowPlacement.Fullscreen },
        )
    }
}
