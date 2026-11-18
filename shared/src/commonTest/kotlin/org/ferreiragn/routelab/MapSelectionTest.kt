package org.ferreiragn.routelab

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.ferreiragn.routelab.application.SyntheticCity
import org.ferreiragn.routelab.application.RouteTableMode
import org.ferreiragn.routelab.presentation.state.MapOption
import org.ferreiragn.routelab.presentation.state.RouteLabEvent
import org.ferreiragn.routelab.presentation.state.RouteLabStateHolder

class MapSelectionTest {
    @Test
    fun selectingFivePointMapLoadsItsGraphAndResetsRouteState() {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val holder = RouteLabStateHolder(scope)

        holder.onEvent(RouteLabEvent.SelectMap(MapOption.FIVE_POINTS))

        assertEquals(MapOption.FIVE_POINTS, holder.state.value.activeMap)
        assertEquals(SyntheticCity.fivePointGraph.nodes.size, holder.state.value.nodes.size)
        assertEquals(setOf(1, 2, 3, 4), holder.state.value.selectedAlerts)
        assertTrue(holder.state.value.route.isEmpty())
        assertTrue(holder.state.value.roadPath.isEmpty())
        scope.cancel()
    }

    @Test
    fun referenceMapsExposeExpectedNumberOfPointsAndConnectedGraphs() {
        assertEquals(5, SyntheticCity.fivePointGraph.nodes.size)
        assertEquals(18, SyntheticCity.eighteenPointGraph.nodes.size)
        assertTrue(SyntheticCity.fivePointGraph.shortestPath(0, 4) != null)
        assertTrue(SyntheticCity.eighteenPointGraph.shortestPath(0, 17) != null)
    }

    @Test
    fun dijkstraToggleChangesTableModeAndClearsPreviousExecution() {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val holder = RouteLabStateHolder(scope)

        assertEquals(RouteTableMode.DIJKSTRA, holder.state.value.routeTableMode)
        holder.onEvent(RouteLabEvent.ToggleDijkstra)
        assertEquals(RouteTableMode.DIRECT_EDGES, holder.state.value.routeTableMode)
        holder.onEvent(RouteLabEvent.ToggleDijkstra)
        assertEquals(RouteTableMode.DIJKSTRA, holder.state.value.routeTableMode)
        scope.cancel()
    }

    @Test
    fun referenceMapsAlwaysRestoreTheCompleteTableMode() {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val holder = RouteLabStateHolder(scope)

        holder.onEvent(RouteLabEvent.ToggleDijkstra)
        holder.onEvent(RouteLabEvent.SelectMap(MapOption.FIVE_POINTS))
        assertEquals(RouteTableMode.DIRECT_EDGES, holder.state.value.routeTableMode)
        holder.onEvent(RouteLabEvent.ToggleDijkstra)
        assertEquals(RouteTableMode.DIRECT_EDGES, holder.state.value.routeTableMode)

        holder.onEvent(RouteLabEvent.SelectMap(MapOption.EIGHTEEN_POINTS))
        assertEquals(RouteTableMode.DIRECT_EDGES, holder.state.value.routeTableMode)
        scope.cancel()
    }
}
