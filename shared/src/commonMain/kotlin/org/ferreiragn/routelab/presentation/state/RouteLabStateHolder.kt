package org.ferreiragn.routelab.presentation.state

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
import org.ferreiragn.routelab.application.SyntheticMap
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
    val drawerPanel: DrawerPanel = DrawerPanel.INFORMATION,
    val activeMap: MapOption = MapOption.SYNTHETIC_MANHATTAN,
    val executionStatus: ExecutionStatus = ExecutionStatus.IDLE,
    val lastExecution: ExecutionMetricsUiState? = null,
)

enum class DrawerPanel(val title: String, val glyph: String) {
    INFORMATION("Informações", "◉"),
    MAPS("Mapas", "⌖"),
    ALGORITHMS("Algoritmos", "⌁"),
}

enum class MapOption(val title: String, val subtitle: String) {
    FIVE_POINTS("Mapa com 5 pontos", "Instância pequena · referência didática"),
    EIGHTEEN_POINTS("Mapa com 18 pontos", "Instância intermediária · referência didática"),
    SYNTHETIC_MANHATTAN("Carta urbana", "Cenário amplo reproduzível · cidade esquemática");

    val scenario: SyntheticMap
        get() = when (this) {
            FIVE_POINTS -> SyntheticMap.FIVE_POINTS
            EIGHTEEN_POINTS -> SyntheticMap.EIGHTEEN_POINTS
            SYNTHETIC_MANHATTAN -> SyntheticMap.URBAN_GRID
        }
}

enum class ExecutionStatus { IDLE, RUNNING, PAUSED, COMPLETED, CANCELLED, FAILED }

data class ExecutionMetricsUiState(
    val algorithm: AlgorithmOption,
    val elapsedNanos: Long,
    val graphNodes: Int,
    val graphEdges: Int,
    val tspStops: Int,
    val routeCost: Long?,
    val referenceCost: Long? = null,
    val referenceIsProvenOptimal: Boolean = false,
)

sealed interface RouteLabEvent {
    data class ToggleAlert(val id: Int) : RouteLabEvent
    data class SelectAlgorithm(val option: AlgorithmOption) : RouteLabEvent
    data object Calculate : RouteLabEvent
    data object Cancel : RouteLabEvent
    data object ToggleDrawer : RouteLabEvent
    data class SelectDrawerPanel(val panel: DrawerPanel) : RouteLabEvent
    data object CloseDrawer : RouteLabEvent
    data object PauseExecution : RouteLabEvent
    data object ResumeExecution : RouteLabEvent
    data object ResetExecution : RouteLabEvent
    data class SelectMap(val map: MapOption) : RouteLabEvent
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
            is RouteLabEvent.SelectDrawerPanel -> _state.value = _state.value.copy(drawerPanel = event.panel)
            is RouteLabEvent.SelectMap -> selectMap(event.map)
            RouteLabEvent.CloseDrawer -> _state.value = _state.value.copy(drawerOpen = false)
            RouteLabEvent.PauseExecution -> if (_state.value.running) {
                executionId++
                calculation?.cancel()
                calculation = null
                _state.value = _state.value.copy(running = false, executionStatus = ExecutionStatus.PAUSED, message = "Execução pausada.")
            }
            RouteLabEvent.ResumeExecution -> if (_state.value.executionStatus == ExecutionStatus.PAUSED) calculate()
            RouteLabEvent.ResetExecution -> resetExecution()
        }
    }

    private fun selectMap(map: MapOption) {
        if (_state.value.running || map == _state.value.activeMap) return
        val graph = SyntheticCity.graphFor(map.scenario)
        val selectedAlerts = graph.nodes.filter { it.selectableAlert }.take(3).map { it.id }.toSet()
        _state.value = _state.value.copy(
            activeMap = map,
            nodes = graph.nodes,
            edges = graph.edges,
            selectedAlerts = selectedAlerts,
            route = emptyList(),
            roadPath = emptyList(),
            cost = null,
            elapsedMillis = null,
            lastExecution = null,
            executionStatus = ExecutionStatus.IDLE,
            message = "Mapa alterado para ${map.title}.",
        )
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
        val planner = RoutePlanner(SyntheticCity.graphFor(snapshot.activeMap.scenario))
        _state.value = snapshot.copy(running = true, executionStatus = ExecutionStatus.RUNNING, message = null, route = emptyList(), roadPath = emptyList(), cost = null)
        calculation = scope.launch(Dispatchers.Default) {
            val prepared = planner.prepare(snapshot.selectedAlerts.sorted())
            var result: RoutePlanningResult? = null
            val elapsed = measureTime { result = planner.solve(prepared, snapshot.algorithm) }
            if (currentExecutionId != executionId) return@launch
            val resolved = result ?: return@launch
            _state.value = when (resolved) {
                is RoutePlanningResult.Success -> _state.value.copy(
                    running = false,
                    executionStatus = ExecutionStatus.COMPLETED,
                    message = "Rota validada: base → alertas selecionados → base.",
                    route = resolved.plan.stopIds,
                    roadPath = resolved.plan.roadPath,
                    cost = resolved.plan.cost,
                    elapsedMillis = elapsed.inWholeMilliseconds,
                    lastExecution = ExecutionMetricsUiState(snapshot.algorithm, elapsed.inWholeNanoseconds, snapshot.nodes.size, snapshot.edges.size, snapshot.selectedAlerts.size + 1, resolved.plan.cost),
                )
                is RoutePlanningResult.Failure -> _state.value.copy(
                    running = false,
                    executionStatus = ExecutionStatus.FAILED,
                    message = resolved.message,
                    elapsedMillis = elapsed.inWholeMilliseconds,
                    lastExecution = ExecutionMetricsUiState(snapshot.algorithm, elapsed.inWholeNanoseconds, snapshot.nodes.size, snapshot.edges.size, snapshot.selectedAlerts.size + 1, null),
                )
            }
        }
    }

    private fun cancelCurrentExecution() {
        executionId++
        calculation?.cancel()
        calculation = null
        if (_state.value.running) {
            _state.value = _state.value.copy(running = false, executionStatus = ExecutionStatus.CANCELLED, message = "Execução cancelada.")
        }
    }

    private fun resetExecution() {
        cancelCurrentExecution()
        _state.value = _state.value.copy(executionStatus = ExecutionStatus.IDLE, message = null, route = emptyList(), roadPath = emptyList(), cost = null, elapsedMillis = null, lastExecution = null)
    }
}
