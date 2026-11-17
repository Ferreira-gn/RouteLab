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
