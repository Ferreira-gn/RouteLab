package org.ferreiragn.routelab.presentation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.ferreiragn.routelab.application.AlgorithmOption
import org.ferreiragn.routelab.application.RoutePlanner
import org.ferreiragn.routelab.application.RoutePlanningResult
import org.ferreiragn.routelab.application.SyntheticCity
import org.ferreiragn.routelab.domain.graph.StreetEdge
import org.ferreiragn.routelab.domain.graph.StreetNode
import kotlin.time.measureTime

data class RouteLabState(
    val nodes: List<StreetNode> = SyntheticCity.graph.nodes,
    val edges: List<StreetEdge> = SyntheticCity.graph.edges,
    val selectedAlerts: Set<Int> = SyntheticCity.alerts.take(3).map { it.id }.toSet(),
    val algorithm: AlgorithmOption = AlgorithmOption.NEAREST,
    val running: Boolean = false,
    val message: String? = null,
    val route: List<Int> = emptyList(),
    val roadPath: List<Int> = emptyList(),
    val cost: Long? = null,
    val elapsedMillis: Long? = null,
    val drawerOpen: Boolean = false,
)

sealed interface RouteLabEvent {
    data class ToggleAlert(val id: Int) : RouteLabEvent
    data class SelectAlgorithm(val option: AlgorithmOption) : RouteLabEvent
    data object Calculate : RouteLabEvent
    data object Cancel : RouteLabEvent
    data object ToggleDrawer : RouteLabEvent
}

class RouteLabStateHolder(
    private val scope: CoroutineScope,
    private val planner: RoutePlanner = RoutePlanner(SyntheticCity.graph),
) {
    private val _state = MutableStateFlow(RouteLabState())
    val state: StateFlow<RouteLabState> = _state.asStateFlow()
    private var calculation: Job? = null
    private var executionId: Long = 0

    fun onEvent(event: RouteLabEvent) {
        when (event) {
            is RouteLabEvent.ToggleAlert -> toggleAlert(event.id)
            is RouteLabEvent.SelectAlgorithm -> {
                cancelCurrentExecution()
                _state.value = _state.value.copy(algorithm = event.option)
            }
            RouteLabEvent.Calculate -> calculate()
            RouteLabEvent.Cancel -> cancelCurrentExecution()
            RouteLabEvent.ToggleDrawer -> _state.value = _state.value.copy(drawerOpen = !_state.value.drawerOpen)
        }
    }

    private fun toggleAlert(id: Int) {
        cancelCurrentExecution()
        val selected = _state.value.selectedAlerts.toMutableSet()
        if (!selected.add(id)) selected.remove(id)
        _state.value = _state.value.copy(selectedAlerts = selected, route = emptyList(), roadPath = emptyList(), cost = null)
    }

    private fun calculate() {
        calculation?.cancel()
        val currentExecutionId = ++executionId
        val snapshot = _state.value
        _state.value = snapshot.copy(running = true, message = null, route = emptyList(), roadPath = emptyList(), cost = null)
        calculation = scope.launch(Dispatchers.Default) {
            val prepared = planner.prepare(snapshot.selectedAlerts.sorted())
            var result: RoutePlanningResult? = null
            val elapsed = measureTime { result = planner.solve(prepared, snapshot.algorithm) }
            if (currentExecutionId != executionId) return@launch
            val resolved = result ?: return@launch
            _state.value = when (resolved) {
                is RoutePlanningResult.Success -> _state.value.copy(
                    running = false,
                    message = "Rota validada: base → alertas selecionados → base.",
                    route = resolved.plan.stopIds,
                    roadPath = resolved.plan.roadPath,
                    cost = resolved.plan.cost,
                    elapsedMillis = elapsed.inWholeMilliseconds,
                )
                is RoutePlanningResult.Failure -> _state.value.copy(
                    running = false,
                    message = resolved.message,
                    elapsedMillis = elapsed.inWholeMilliseconds,
                )
            }
        }
    }

    private fun cancelCurrentExecution() {
        executionId++
        calculation?.cancel()
        calculation = null
        if (_state.value.running) {
            _state.value = _state.value.copy(running = false, message = "Execução cancelada.")
        }
    }
}
