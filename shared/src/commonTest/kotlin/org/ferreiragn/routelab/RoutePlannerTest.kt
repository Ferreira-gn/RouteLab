package org.ferreiragn.routelab

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.ferreiragn.routelab.application.AlgorithmOption
import org.ferreiragn.routelab.application.RoutePlanner
import org.ferreiragn.routelab.application.RoutePlanningResult
import org.ferreiragn.routelab.application.SyntheticCity
import org.ferreiragn.routelab.domain.graph.StreetEdge
import org.ferreiragn.routelab.domain.graph.StreetGraph
import org.ferreiragn.routelab.domain.graph.StreetNode

class RoutePlannerTest {
    @Test
    fun syntheticCityHasMoreThanFiftyNodesAndDeadEnds() {
        assertTrue(SyntheticCity.graph.nodes.size > 100)
        assertTrue(SyntheticCity.graph.hasDeadEnds)
        assertEquals(SyntheticCity.graph.nodes.size - 1, SyntheticCity.alerts.size)
    }

    @Test
    fun syntheticCityHasNoCrossingOrDuplicatedStreetSegments() {
        val nodes = SyntheticCity.graph.nodes.associateBy { it.id }
        val edges = SyntheticCity.graph.edges
        val uniqueConnections = edges.map { minOf(it.from, it.to) to maxOf(it.from, it.to) }.toSet()

        assertEquals(edges.size, uniqueConnections.size)
        for (firstIndex in edges.indices) {
            for (secondIndex in firstIndex + 1 until edges.size) {
                val first = edges[firstIndex]
                val second = edges[secondIndex]
                if (setOf(first.from, first.to).intersect(setOf(second.from, second.to)).isNotEmpty()) continue
                assertTrue(!properlyCross(
                    nodes.getValue(first.from), nodes.getValue(first.to),
                    nodes.getValue(second.from), nodes.getValue(second.to),
                ))
            }
        }
    }

    @Test
    fun shortestPathUsesStreetCostsAndReconstructsTheRoute() {
        val graph = StreetGraph(
            nodes = listOf(StreetNode(0, "Base", 0f, 0f), StreetNode(1, "A", 0f, 0f), StreetNode(2, "B", 0f, 0f)),
            edges = listOf(StreetEdge(0, 1, 5), StreetEdge(1, 2, 3), StreetEdge(0, 2, 20)),
        )

        val path = graph.shortestPath(0, 2)

        assertEquals(listOf(0, 1, 2), path?.nodes)
        assertEquals(8, path?.cost)
    }

    @Test
    fun plannerBuildsAValidClosedRouteFromTheSelectedAlerts() {
        val planner = RoutePlanner(SyntheticCity.graph)
        val problem = planner.prepare(listOf(1, 2, 4))

        val result = planner.solve(problem, AlgorithmOption.HELD_KARP)

        val success = assertIs<RoutePlanningResult.Success>(result)
        assertEquals(0, success.plan.stopIds.first())
        assertEquals(0, success.plan.stopIds.last())
        assertEquals(setOf(1, 2, 4), success.plan.stopIds.drop(1).dropLast(1).toSet())
        assertTrue(success.plan.roadPath.first() == 0)
        assertTrue(success.plan.roadPath.last() == 0)
    }

    @Test
    fun plannerReportsAnUnreachableInstance() {
        val graph = StreetGraph(
            nodes = listOf(StreetNode(0, "Base", 0f, 0f), StreetNode(1, "A", 0f, 0f), StreetNode(2, "B", 0f, 0f)),
            edges = listOf(StreetEdge(0, 1, 4)),
        )
        val result = RoutePlanner(graph).solve(RoutePlanner(graph).prepare(listOf(1, 2)), AlgorithmOption.NEAREST)

        assertIs<RoutePlanningResult.Failure>(result)
    }
}

private fun properlyCross(
    firstFrom: StreetNode,
    firstTo: StreetNode,
    secondFrom: StreetNode,
    secondTo: StreetNode,
): Boolean {
    fun orientation(a: StreetNode, b: StreetNode, c: StreetNode): Double =
        (b.x - a.x).toDouble() * (c.y - a.y) - (b.y - a.y).toDouble() * (c.x - a.x)

    val firstAgainstSecondFrom = orientation(firstFrom, firstTo, secondFrom)
    val firstAgainstSecondTo = orientation(firstFrom, firstTo, secondTo)
    val secondAgainstFirstFrom = orientation(secondFrom, secondTo, firstFrom)
    val secondAgainstFirstTo = orientation(secondFrom, secondTo, firstTo)
    return firstAgainstSecondFrom * firstAgainstSecondTo < 0 && secondAgainstFirstFrom * secondAgainstFirstTo < 0
}
