package org.ferreiragn.routelab

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.ferreiragn.routelab.presentation.state.DrawerPanel
import org.ferreiragn.routelab.presentation.state.RouteLabEvent
import org.ferreiragn.routelab.presentation.state.RouteLabStateHolder

class RouteLabDrawerStateTest {
    @Test
    fun drawerCanOpenSelectPanelAndCloseWithoutResettingSelection() {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val holder = RouteLabStateHolder(scope)

        holder.onEvent(RouteLabEvent.ToggleDrawer)
        holder.onEvent(RouteLabEvent.SelectDrawerPanel(DrawerPanel.ALGORITHMS))

        assertTrue(holder.state.value.drawerOpen)
        assertEquals(DrawerPanel.ALGORITHMS, holder.state.value.drawerPanel)

        holder.onEvent(RouteLabEvent.CloseDrawer)

        assertFalse(holder.state.value.drawerOpen)
        assertEquals(DrawerPanel.ALGORITHMS, holder.state.value.drawerPanel)
        scope.cancel()
    }

    @Test
    fun historyDrawerIsExclusiveToControlDrawer() {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val holder = RouteLabStateHolder(scope)

        holder.onEvent(RouteLabEvent.ToggleHistoryDrawer)

        assertTrue(holder.state.value.historyDrawerOpen)
        assertFalse(holder.state.value.drawerOpen)

        holder.onEvent(RouteLabEvent.ToggleDrawer)

        assertTrue(holder.state.value.drawerOpen)
        assertFalse(holder.state.value.historyDrawerOpen)
        scope.cancel()
    }
}
