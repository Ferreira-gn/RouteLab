package org.ferreiragn.routelab.domain.algorithm

import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Tabela com a distância de cada ponto a cada outro. É a única entrada que os
 * algoritmos do TSP conhecem: eles não sabem se ela veio de coordenadas, de um
 * grafo completo ou do fecho métrico calculado pelo Dijkstra.
 *
 * Um valor igual ou maior que [SEM_ARESTA] significa "não existe ligação direta".
 */
class MatrizDistancias(valores: Array<IntArray>) {

    private val d: Array<IntArray> = Array(valores.size) { valores[it].copyOf() }

    val tamanho: Int = d.size

    init {
        require(tamanho > 0) { "A matriz precisa ter pelo menos um ponto." }
        require(d.all { it.size == tamanho }) { "A matriz precisa ser quadrada." }
    }

    operator fun get(i: Int, j: Int): Int = d[i][j]

    fun existeAresta(i: Int, j: Int): Boolean = d[i][j] < SEM_ARESTA

    /** Verdadeiro quando a ida custa o mesmo que a volta para todos os pares. */
    val ehSimetrica: Boolean by lazy {
        (0 until tamanho).all { i -> (i + 1 until tamanho).all { j -> d[i][j] == d[j][i] } }
    }

    /** Custo do ciclo que percorre [rota] na ordem dada e volta ao primeiro ponto. */
    fun custoDaRota(rota: List<Int>): Long {
        if (rota.size <= 1) return 0L
        var total = 0L
        for (i in rota.indices) total += d[rota[i]][rota[(i + 1) % rota.size]]
        return total
    }

    /** A rota contém cada ponto da matriz exatamente uma vez? */
    fun rotaEhPermutacao(rota: List<Int>): Boolean =
        rota.size == tamanho && rota.toSet() == (0 until tamanho).toSet()

    /** Valida uma permutação que também fecha usando somente ligações existentes. */
    fun rotaEhCiclo(rota: List<Int>): Boolean {
        if (!rotaEhPermutacao(rota)) return false
        return rota.indices.all { index -> existeAresta(rota[index], rota[(index + 1) % tamanho]) }
    }

    companion object {
        /** Valor reservado para "sem ligação". Metade do limite do Int evita estouro nas somas. */
        const val SEM_ARESTA: Int = Int.MAX_VALUE / 4

        /**
         * Distâncias euclidianas entre pontos, arredondadas para inteiros depois de
         * multiplicadas por [escala] (a escala preserva casas decimais).
         */
        fun deCoordenadas(pontos: List<Pair<Double, Double>>, escala: Int = 100): MatrizDistancias {
            val n = pontos.size
            val valores = Array(n) { i ->
                IntArray(n) { j ->
                    val (x1, y1) = pontos[i]
                    val (x2, y2) = pontos[j]
                    (hypot(x1 - x2, y1 - y2) * escala).roundToInt()
                }
            }
            return MatrizDistancias(valores)
        }
    }
}
