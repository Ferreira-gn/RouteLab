package org.ferreiragn.routelab.application

import org.ferreiragn.routelab.domain.algorithm.DoisOpt
import org.ferreiragn.routelab.domain.algorithm.ForcaBruta
import org.ferreiragn.routelab.domain.algorithm.HeuristicaComMelhoria
import org.ferreiragn.routelab.domain.algorithm.HeldKarp
import org.ferreiragn.routelab.domain.algorithm.MatrizDistancias
import org.ferreiragn.routelab.domain.algorithm.LimiteComputacionalException
import org.ferreiragn.routelab.domain.algorithm.ResolvedorTsp
import org.ferreiragn.routelab.domain.algorithm.SolucaoTsp
import org.ferreiragn.routelab.domain.algorithm.VizinhoMaisProximo
import org.ferreiragn.routelab.domain.graph.StreetGraph

enum class RouteTableMode(val title: String, val description: String) {
    DIJKSTRA("Com Dijkstra", "Usa o menor caminho viário entre cada par de paradas."),
    DIRECT_EDGES("Sem Dijkstra", "Usa somente arestas diretas entre as paradas."),
}

enum class AlgorithmCategory(val title: String) {
    FIXED("Fixo"),
    HEURISTIC("Heurístico"),
}

enum class AlgorithmOption(
    val title: String,
    val description: String,
    val exact: Boolean,
    val category: AlgorithmCategory,
    val complexity: String,
) {
    NEAREST("Vizinho mais próximo", "Constrói rapidamente uma rota escolhendo o alerta mais próximo.", false, AlgorithmCategory.HEURISTIC, "O(n²)"),
    TWO_OPT("Vizinho + 2-opt", "Melhora a rota inicial trocando trechos que reduzem o custo.", false, AlgorithmCategory.HEURISTIC, "O(n² · iterações)"),
    BRUTE_FORCE("Força bruta", "Testa todas as ordens; referência exata para instâncias pequenas.", true, AlgorithmCategory.FIXED, "O(n!)"),
    HELD_KARP("Held-Karp", "Programação dinâmica exata baseada em subconjuntos.", true, AlgorithmCategory.FIXED, "O(n² · 2ⁿ)"),
}

data class PreparedRouteProblem(
    val stopIds: List<Int>,
    val distances: MatrizDistancias,
    val legs: Array<Array<List<Int>?>>,
    val tableMode: RouteTableMode,
)

data class RoutePlan(
    val stopIds: List<Int>,
    val roadPath: List<Int>,
    val cost: Long,
    val iterations: Long,
)

sealed interface RoutePlanningResult {
    data class Success(val plan: RoutePlan) : RoutePlanningResult
    data class Failure(val message: String, val isComputationalLimit: Boolean = false) : RoutePlanningResult
}

class RoutePlanner(private val graph: StreetGraph) {
    fun prepare(alertIds: List<Int>, tableMode: RouteTableMode = RouteTableMode.DIJKSTRA): PreparedRouteProblem {
        val stopIds = listOf(0) + alertIds.distinct()
        val legs = Array(stopIds.size) { Array<List<Int>?>(stopIds.size) { null } }
        val costs = Array(stopIds.size) { i ->
            IntArray(stopIds.size) { j ->
                pathBetween(stopIds[i], stopIds[j], tableMode)?.let {
                    legs[i][j] = it.nodes
                    it.cost
                } ?: MatrizDistancias.SEM_ARESTA
            }
        }
        return PreparedRouteProblem(stopIds, MatrizDistancias(costs), legs, tableMode)
    }

    private fun pathBetween(from: Int, to: Int, tableMode: RouteTableMode) = when (tableMode) {
        RouteTableMode.DIJKSTRA -> graph.shortestPath(from, to)
        RouteTableMode.DIRECT_EDGES -> graph.directPath(from, to)
    }

    fun solve(problem: PreparedRouteProblem, option: AlgorithmOption): RoutePlanningResult {
        val solver: ResolvedorTsp = when (option) {
            AlgorithmOption.NEAREST -> VizinhoMaisProximo()
            AlgorithmOption.TWO_OPT -> HeuristicaComMelhoria(VizinhoMaisProximo(), DoisOpt())
            AlgorithmOption.BRUTE_FORCE -> ForcaBruta()
            AlgorithmOption.HELD_KARP -> HeldKarp()
        }
        val solution = try {
            solver.resolver(problem.distances)
        } catch (error: LimiteComputacionalException) {
            return RoutePlanningResult.Failure(
                message = error.message ?: "O algoritmo atingiu o limite computacional.",
                isComputationalLimit = true,
            )
        } catch (error: IllegalArgumentException) {
            return RoutePlanningResult.Failure(error.message ?: "O algoritmo não aceita esta instância.")
        }
        return solution?.let { buildPlan(problem, it) }
            ?: RoutePlanningResult.Failure("Não existe uma rota que retorne à base.")
    }

    private fun buildPlan(problem: PreparedRouteProblem, solution: SolucaoTsp): RoutePlanningResult {
        if (!problem.distances.rotaEhCiclo(solution.rota)) {
            return RoutePlanningResult.Failure("O algoritmo devolveu uma rota inválida.")
        }
        val expectedCost = problem.distances.custoDaRota(solution.rota)
        if (expectedCost != solution.custo) {
            return RoutePlanningResult.Failure("O custo informado pelo algoritmo não confere com a matriz.")
        }
        val closed = solution.rota + solution.rota.first()
        val roadPath = buildList {
            for (index in 0 until closed.lastIndex) {
                val leg = problem.legs[closed[index]][closed[index + 1]]
                    ?: return RoutePlanningResult.Failure("A rota contém um trecho viário inexistente.")
                if (isEmpty()) addAll(leg) else addAll(leg.drop(1))
            }
        }
        if (problem.tableMode == RouteTableMode.DIRECT_EDGES &&
            (roadPath.dropLast(1).size != roadPath.dropLast(1).toSet().size || roadPath != closed.map(problem.stopIds::get))
        ) {
            return RoutePlanningResult.Failure("A rota direta contém uma repetição ou uma interseção intermediária.")
        }
        return RoutePlanningResult.Success(
            RoutePlan(
                stopIds = (solution.rota + solution.rota.first()).map(problem.stopIds::get),
                roadPath = roadPath,
                cost = expectedCost,
                iterations = solution.iteracoes,
            ),
        )
    }
}
