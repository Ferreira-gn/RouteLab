package org.ferreiragn.routelab.domain.graph

data class StreetNode(
    val id: Int,
    val name: String,
    val x: Float,
    val y: Float,
    val kind: StreetNodeKind = StreetNodeKind.INTERSECTION,
    val selectableAlert: Boolean = false,
)

enum class StreetNodeKind {
    BASE,
    INTERSECTION,
    ALERT,
}

data class StreetEdge(
    val from: Int,
    val to: Int,
    val cost: Int,
    val kind: StreetEdgeKind = StreetEdgeKind.STREET,
)

enum class StreetEdgeKind {
    STREET,
    AVENUE,
}

data class StreetPath(val nodes: List<Int>, val cost: Int)

class StreetGraph(
    nodes: List<StreetNode>,
    edges: List<StreetEdge>,
    directed: Boolean = false,
) {
    val nodes: List<StreetNode> = nodes.toList()
    val edges: List<StreetEdge> = edges.toList()
    private val nodeIds = this.nodes.map { it.id }.toSet()
    private val adjacency: Map<Int, List<StreetEdge>> = buildMap {
        for (node in this@StreetGraph.nodes) put(node.id, mutableListOf())
        for (edge in edges) {
            require(edge.from in nodeIds && edge.to in nodeIds) { "Aresta referencia um nó inexistente." }
            require(edge.cost >= 0) { "Custos de rua não podem ser negativos." }
            getValue(edge.from).add(edge)
            if (!directed) getValue(edge.to).add(StreetEdge(edge.to, edge.from, edge.cost, edge.kind))
        }
    }.mapValues { it.value.toList() }

    val hasDeadEnds: Boolean = nodes.any { adjacency.getValue(it.id).size <= 1 }

    fun shortestPath(from: Int, to: Int): StreetPath? {
        require(from in nodeIds && to in nodeIds) { "Caminho referencia um nó inexistente." }
        if (from == to) return StreetPath(listOf(from), 0)

        val distances = nodeIds.associateWith { Int.MAX_VALUE }.toMutableMap()
        val previous = mutableMapOf<Int, Int>()
        val remaining = nodeIds.toMutableSet()
        distances[from] = 0

        while (remaining.isNotEmpty()) {
            val current = remaining.minByOrNull { distances.getValue(it) } ?: break
            remaining.remove(current)
            val currentCost = distances.getValue(current)
            if (currentCost == Int.MAX_VALUE || current == to) break
            for (edge in adjacency.getValue(current)) {
                val newCost = currentCost + edge.cost
                if (newCost < distances.getValue(edge.to)) {
                    distances[edge.to] = newCost
                    previous[edge.to] = current
                }
            }
        }

        if (distances.getValue(to) == Int.MAX_VALUE) return null
        val path = buildList {
            var current: Int? = to
            while (current != null) {
                add(current)
                current = previous[current]
            }
        }.reversed()
        return StreetPath(path, distances.getValue(to))
    }

    /** Retorna somente o trecho direto; não procura caminhos intermediários. */
    fun directPath(from: Int, to: Int): StreetPath? {
        require(from in nodeIds && to in nodeIds) { "Caminho referencia um nó inexistente." }
        if (from == to) return StreetPath(listOf(from), 0)
        return adjacency.getValue(from)
            .firstOrNull { it.to == to }
            ?.let { StreetPath(listOf(from, to), it.cost) }
    }
}
