package org.ferreiragn.routelab.application

import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random
import org.ferreiragn.routelab.domain.graph.StreetEdge
import org.ferreiragn.routelab.domain.graph.StreetEdgeKind
import org.ferreiragn.routelab.domain.graph.StreetGraph
import org.ferreiragn.routelab.domain.graph.StreetNode
import org.ferreiragn.routelab.domain.graph.StreetNodeKind

/** Malha fictícia planar, espaçada e reproduzível. */
object SyntheticCity {
    private const val columns = 14
    private const val rows = 12
    private const val corePointCount = columns * rows
    private const val deadEndCount = 18
    private const val seed = 20261130
    private val avenueRows = setOf(2, 6, 9)
    private val avenueColumns = setOf(3, 7, 11)

    val graph: StreetGraph = generate()
    val alerts: List<StreetNode> = graph.nodes.filter { it.selectableAlert }

    /** Cenários didáticos reproduzíveis derivados das referências visuais em [temp]. */
    val fivePointGraph: StreetGraph = generateFivePointGraph()
    val eighteenPointGraph: StreetGraph = generateEighteenPointGraph()

    fun graphFor(map: SyntheticMap): StreetGraph = when (map) {
        SyntheticMap.FIVE_POINTS -> fivePointGraph
        SyntheticMap.EIGHTEEN_POINTS -> eighteenPointGraph
        SyntheticMap.URBAN_GRID -> graph
    }

    private fun generate(): StreetGraph {
        val random = Random(seed)
        val nodes = buildCoreNodes(random).toMutableList()
        val deadEndParents = boundaryParents().filterIndexed { index, _ -> index % 2 == 0 }.take(deadEndCount)
        val deadEndStartId = nodes.size

        deadEndParents.forEachIndexed { index, parentId ->
            val parent = nodes[parentId]
            val (dx, dy) = outwardOffset(parentId)
            nodes += StreetNode(
                id = deadEndStartId + index,
                name = "Beco ${index.toString().padStart(2, '0')}",
                x = (parent.x + dx).coerceIn(.025f, .975f),
                y = (parent.y + dy).coerceIn(.025f, .975f),
                kind = StreetNodeKind.ALERT,
                selectableAlert = true,
            )
        }

        val edges = buildList {
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    val id = row * columns + column
                    if (column + 1 < columns) add(road(id, id + 1, nodes, random, row in avenueRows))
                    if (row + 1 < rows) add(road(id, id + columns, nodes, random, column in avenueColumns))
                    if (row + 1 < rows && column + 1 < columns && (id + row * 3) % 3 == 0) {
                        val diagonalFrom = if ((id + row) % 2 == 0) id else id + 1
                        val diagonalTo = if (diagonalFrom == id) id + columns + 1 else id + columns
                        add(road(diagonalFrom, diagonalTo, nodes, random, avenue = false))
                    }
                }
            }
            deadEndParents.forEachIndexed { index, parentId ->
                add(road(parentId, deadEndStartId + index, nodes, random, avenue = false))
            }
        }
        return StreetGraph(nodes, edges)
    }

    private fun generateFivePointGraph(): StreetGraph {
        val nodes = listOf(
            StreetNode(0, "Base", .12f, .50f, StreetNodeKind.BASE, false),
            StreetNode(1, "Alerta 2", .49f, .16f, StreetNodeKind.ALERT, true),
            StreetNode(2, "Alerta 3", .83f, .50f, StreetNodeKind.ALERT, true),
            StreetNode(3, "Alerta 4", .33f, .82f, StreetNodeKind.ALERT, true),
            StreetNode(4, "Alerta 5", .68f, .82f, StreetNodeKind.ALERT, true),
        )
        val edges = listOf(
            StreetEdge(0, 1, 2), StreetEdge(0, 3, 3), StreetEdge(0, 4, 6),
            StreetEdge(1, 2, 4), StreetEdge(1, 3, 3), StreetEdge(2, 3, 7),
            StreetEdge(2, 4, 3), StreetEdge(3, 4, 3),
        )
        return StreetGraph(nodes, edges)
    }

    private fun generateEighteenPointGraph(): StreetGraph {
        val positions = listOf(
            .06f to .52f, .08f to .20f, .24f to .13f, .43f to .13f, .63f to .10f,
            .80f to .17f, .95f to .06f, .23f to .39f, .47f to .33f, .67f to .39f,
            .88f to .38f, .10f to .76f, .32f to .72f, .55f to .69f, .69f to .58f,
            .50f to .90f, .70f to .86f, .88f to .81f,
        )
        val nodes = positions.mapIndexed { index, (x, y) ->
            StreetNode(
                id = index,
                name = if (index == 0) "Base" else "Alerta ${index + 1}",
                x = x,
                y = y,
                kind = if (index == 0) StreetNodeKind.BASE else StreetNodeKind.ALERT,
                selectableAlert = index != 0,
            )
        }
        val weightedEdges = listOf(
            Triple(0, 1, 20), Triple(0, 7, 39), Triple(0, 11, 29),
            Triple(1, 2, 25), Triple(1, 7, 28), Triple(1, 11, 39), Triple(1, 12, 29),
            Triple(2, 3, 25), Triple(2, 7, 30), Triple(2, 12, 30), Triple(2, 13, 54),
            Triple(3, 4, 25), Triple(3, 8, 23), Triple(3, 9, 33), Triple(3, 10, 32),
            Triple(3, 13, 23), Triple(4, 5, 17), Triple(4, 6, 42), Triple(4, 8, 39),
            Triple(4, 9, 35), Triple(5, 6, 17), Triple(5, 9, 19), Triple(5, 10, 12),
            Triple(5, 16, 30), Triple(6, 10, 38), Triple(6, 17, 26), Triple(7, 8, 34),
            Triple(7, 12, 25), Triple(8, 9, 26), Triple(8, 13, 56), Triple(8, 14, 30),
            Triple(9, 10, 24), Triple(9, 13, 20), Triple(9, 14, 19), Triple(10, 14, 26),
            Triple(10, 17, 36), Triple(11, 12, 25), Triple(11, 13, 37), Triple(12, 13, 27),
            Triple(12, 15, 43), Triple(13, 14, 24), Triple(13, 15, 19), Triple(13, 16, 17),
            Triple(14, 15, 20), Triple(14, 16, 18), Triple(15, 16, 17), Triple(16, 17, 15),
        )
        return StreetGraph(nodes, weightedEdges.map { (from, to, cost) -> StreetEdge(from, to, cost) })
    }

    private fun buildCoreNodes(random: Random): List<StreetNode> = buildList {
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                val id = row * columns + column
                add(
                    StreetNode(
                        id = id,
                        name = if (id == 0) "Base Aranha" else "Ponto ${id.toString().padStart(3, '0')}",
                        x = .045f + column * .0685f + random.nextFloatIn(-.008f, .008f),
                        y = .055f + row * .080f + random.nextFloatIn(-.008f, .008f),
                        kind = if (id == 0) StreetNodeKind.BASE else StreetNodeKind.ALERT,
                        selectableAlert = id != 0,
                    ),
                )
            }
        }
    }

    private fun road(from: Int, to: Int, nodes: List<StreetNode>, random: Random, avenue: Boolean): StreetEdge {
        val distance = hypot((nodes[from].x - nodes[to].x) * 100.0, (nodes[from].y - nodes[to].y) * 100.0)
        val cost = (distance.roundToInt() + random.nextInt(2, 7)).coerceAtLeast(2)
        return StreetEdge(from, to, cost, if (avenue) StreetEdgeKind.AVENUE else StreetEdgeKind.STREET)
    }

    private fun boundaryParents(): List<Int> = buildList {
        addAll((0 until columns).toList())
        addAll((1 until rows).map { it * columns + columns - 1 })
        addAll((1 until rows).map { it * columns })
    }

    private fun outwardOffset(id: Int): Pair<Float, Float> = when {
        id / columns == 0 -> 0f to -.04f
        id / columns == rows - 1 -> 0f to .04f
        id % columns == 0 -> -.04f to 0f
        else -> .04f to 0f
    }

    private fun Random.nextFloatIn(min: Float, max: Float): Float = min + nextFloat() * (max - min)

}

enum class SyntheticMap {
    FIVE_POINTS,
    EIGHTEEN_POINTS,
    URBAN_GRID,
}
