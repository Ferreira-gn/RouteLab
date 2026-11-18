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
import org.ferreiragn.routelab.application.RouteTableMode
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
    val routeTableMode: RouteTableMode = RouteTableMode.DIJKSTRA,
    val running: Boolean = false,
    val message: String? = null,
    val route: List<Int> = emptyList(),
    val roadPath: List<Int> = emptyList(),
    val cost: Long? = null,
    val elapsedMillis: Long? = null,
    val drawerOpen: Boolean = false,
    val historyDrawerOpen: Boolean = false,
    val drawerPanel: DrawerPanel = DrawerPanel.INFORMATION,
    val activeMap: MapOption = MapOption.SYNTHETIC_MANHATTAN,
    val executionStatus: ExecutionStatus = ExecutionStatus.IDLE,
    val lastExecution: ExecutionMetricsUiState? = null,
    val executionHistory: List<ExecutionMetricsUiState> = emptyList(),
)

enum class DrawerPanel(val title: String, val glyph: String) {
    INFORMATION("Informações", "◉"),
    MAPS("Mapas", "⌖"),
    ALGORITHMS("Algoritmos", "⌁"),
}

enum class MapOption(
    val title: String,
    val subtitle: String,
    val usesDirectTable: Boolean,
    val selectsAllAlerts: Boolean,
) {
    FIVE_POINTS("Mapa com 5 pontos", "Ciclo hamiltoniano direto · instância pequena", true, true),
    EIGHTEEN_POINTS("Mapa com 18 pontos", "Ciclo hamiltoniano direto · instância intermediária", true, true),
    SYNTHETIC_MANHATTAN("Carta urbana", "Grafo não hamiltoniano · cidade esquemática", false, false);

    val scenario: SyntheticMap
        get() = when (this) {
            FIVE_POINTS -> SyntheticMap.FIVE_POINTS
            EIGHTEEN_POINTS -> SyntheticMap.EIGHTEEN_POINTS
            SYNTHETIC_MANHATTAN -> SyntheticMap.URBAN_GRID
        }
}

enum class ExecutionStatus { IDLE, RUNNING, PAUSED, COMPLETED, CANCELLED, FAILED }

data class ExecutionMetricsUiState(
    val id: Long,
    val map: MapOption,
    val algorithm: AlgorithmOption,
    val routeTableMode: RouteTableMode,
    val elapsedNanos: Long,
    val graphNodes: Int,
    val graphEdges: Int,
    val routeCost: Long?,
    val visitedNodes: Int,
    val traversedEdges: Int,
    val iterations: Long,
    val processingLevel: ProcessingLevel,
    val status: ExecutionStatus,
    val selectedAlerts: List<Int>,
    val message: String? = null,
    val referenceCost: Long? = null,
    val referenceIsProvenOptimal: Boolean = false,
)

enum class ProcessingLevel(val title: String) {
    LOW("Baixo"),
    MEDIUM("Médio"),
    HIGH("Alto"),
}

private fun processingLevel(iterations: Long): ProcessingLevel = when {
    iterations < 100L -> ProcessingLevel.LOW
    iterations < 10_000L -> ProcessingLevel.MEDIUM
    else -> ProcessingLevel.HIGH
}

sealed interface RouteLabEvent {
    data class ToggleAlert(val id: Int) : RouteLabEvent
    data class SelectAlgorithm(val option: AlgorithmOption) : RouteLabEvent
    data object ToggleDijkstra : RouteLabEvent
    data object Calculate : RouteLabEvent
    data object Cancel : RouteLabEvent
    data object ToggleDrawer : RouteLabEvent
    data object ToggleHistoryDrawer : RouteLabEvent
    data object ClearExecutionHistory : RouteLabEvent
    data class SelectDrawerPanel(val panel: DrawerPanel) : RouteLabEvent
    data object CloseDrawer : RouteLabEvent
    data object CloseHistoryDrawer : RouteLabEvent
    data object PauseExecution : RouteLabEvent
    data object ResumeExecution : RouteLabEvent
    data object ResetExecution : RouteLabEvent
    data class SelectMap(val map: MapOption) : RouteLabEvent
}

class RouteLabStateHolder(
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(RouteLabState())
    val state: StateFlow<RouteLabState> = _state.asStateFlow()
    private var calculation: Job? = null
    private var executionId: Long = 0
    private var nextExecutionRecordId: Long = 1

    fun onEvent(event: RouteLabEvent) {
        if (_state.value.message != null) {
            _state.value = _state.value.copy(message = null)
        }
        when (event) {
            is RouteLabEvent.ToggleAlert -> toggleAlert(event.id)
            is RouteLabEvent.SelectAlgorithm -> {
                cancelCurrentExecution()
                _state.value = _state.value.copy(algorithm = event.option)
            }
            RouteLabEvent.ToggleDijkstra -> toggleDijkstra()
            RouteLabEvent.Calculate -> calculate()
            RouteLabEvent.Cancel -> cancelCurrentExecution()
            RouteLabEvent.ToggleDrawer -> _state.value = _state.value.copy(
                drawerOpen = !_state.value.drawerOpen,
                historyDrawerOpen = false,
            )
            RouteLabEvent.ToggleHistoryDrawer -> _state.value = _state.value.copy(
                historyDrawerOpen = !_state.value.historyDrawerOpen,
                drawerOpen = false,
            )
            RouteLabEvent.ClearExecutionHistory -> _state.value = _state.value.copy(executionHistory = emptyList())
            is RouteLabEvent.SelectDrawerPanel -> _state.value = _state.value.copy(drawerPanel = event.panel)
            is RouteLabEvent.SelectMap -> selectMap(event.map)
            RouteLabEvent.CloseDrawer -> _state.value = _state.value.copy(drawerOpen = false)
            RouteLabEvent.CloseHistoryDrawer -> _state.value = _state.value.copy(historyDrawerOpen = false)
            RouteLabEvent.PauseExecution -> if (_state.value.running) {
                executionId++
                calculation?.cancel()
                calculation = null
                _state.value = _state.value.copy(running = false, executionStatus = ExecutionStatus.PAUSED)
            }
            RouteLabEvent.ResumeExecution -> if (_state.value.executionStatus == ExecutionStatus.PAUSED) calculate()
            RouteLabEvent.ResetExecution -> resetExecution()
        }
    }

    private fun toggleDijkstra() {
        if (_state.value.running || _state.value.activeMap.usesDirectTable) return
        val mode = if (_state.value.routeTableMode == RouteTableMode.DIJKSTRA) {
            RouteTableMode.DIRECT_EDGES
        } else {
            RouteTableMode.DIJKSTRA
        }
        _state.value = _state.value.copy(
            routeTableMode = mode,
            route = emptyList(),
            roadPath = emptyList(),
            cost = null,
            elapsedMillis = null,
            lastExecution = null,
            executionStatus = ExecutionStatus.IDLE,
        )
    }

    private fun selectMap(map: MapOption) {
        if (_state.value.running || map == _state.value.activeMap) return
        val graph = SyntheticCity.graphFor(map.scenario)
        val alerts = graph.nodes.filter { it.selectableAlert }
        val selectedAlerts = (if (map.selectsAllAlerts) alerts else alerts.take(3)).map { it.id }.toSet()
        _state.value = _state.value.copy(
            activeMap = map,
            nodes = graph.nodes,
            edges = graph.edges,
            selectedAlerts = selectedAlerts,
            routeTableMode = if (map.usesDirectTable) RouteTableMode.DIRECT_EDGES else RouteTableMode.DIJKSTRA,
            route = emptyList(),
            roadPath = emptyList(),
            cost = null,
            elapsedMillis = null,
            lastExecution = null,
            executionStatus = ExecutionStatus.IDLE,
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
        val executionRecordId = nextExecutionRecordId++
        val planner = RoutePlanner(SyntheticCity.graphFor(snapshot.activeMap.scenario))
        _state.value = snapshot.copy(running = true, executionStatus = ExecutionStatus.RUNNING, message = null, route = emptyList(), roadPath = emptyList(), cost = null)
        calculation = scope.launch(Dispatchers.Default) {
            val prepared = planner.prepare(snapshot.selectedAlerts.sorted(), snapshot.routeTableMode)
            var result: RoutePlanningResult? = null
            val elapsed = measureTime { result = planner.solve(prepared, snapshot.algorithm) }
            if (currentExecutionId != executionId) return@launch
            val resolved = result ?: return@launch
            _state.value = when (resolved) {
                is RoutePlanningResult.Success -> {
                    val metrics = ExecutionMetricsUiState(
                        id = executionRecordId,
                        map = snapshot.activeMap,
                        algorithm = snapshot.algorithm,
                        routeTableMode = snapshot.routeTableMode,
                        elapsedNanos = elapsed.inWholeNanoseconds,
                        graphNodes = snapshot.nodes.size,
                        graphEdges = snapshot.edges.size,
                        routeCost = resolved.plan.cost,
                        visitedNodes = resolved.plan.roadPath.toSet().size,
                        traversedEdges = (resolved.plan.roadPath.size - 1).coerceAtLeast(0),
                        iterations = resolved.plan.iterations,
                        processingLevel = processingLevel(resolved.plan.iterations),
                        status = ExecutionStatus.COMPLETED,
                        selectedAlerts = snapshot.selectedAlerts.sorted(),
                    )
                    _state.value.copy(
                        running = false,
                        executionStatus = ExecutionStatus.COMPLETED,
                        message = null,
                        route = resolved.plan.stopIds,
                        roadPath = resolved.plan.roadPath,
                        cost = resolved.plan.cost,
                        elapsedMillis = elapsed.inWholeMilliseconds,
                        lastExecution = metrics,
                        executionHistory = _state.value.executionHistory + metrics,
                    )
                }
                is RoutePlanningResult.Failure -> {
                    val metrics = ExecutionMetricsUiState(
                        id = executionRecordId,
                        map = snapshot.activeMap,
                        algorithm = snapshot.algorithm,
                        routeTableMode = snapshot.routeTableMode,
                        elapsedNanos = elapsed.inWholeNanoseconds,
                        graphNodes = snapshot.nodes.size,
                        graphEdges = snapshot.edges.size,
                        routeCost = null,
                        visitedNodes = 0,
                        traversedEdges = 0,
                        iterations = 0,
                        processingLevel = ProcessingLevel.LOW,
                        status = ExecutionStatus.FAILED,
                        selectedAlerts = snapshot.selectedAlerts.sorted(),
                        message = resolved.message,
                    )
                    _state.value.copy(
                        running = false,
                        executionStatus = ExecutionStatus.FAILED,
                        message = resolved.message.takeIf { resolved.isComputationalLimit },
                        elapsedMillis = elapsed.inWholeMilliseconds,
                        lastExecution = metrics,
                        executionHistory = _state.value.executionHistory + metrics,
                    )
                }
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
