package org.ferreiragn.routelab.domain.algorithm

/**
 * Resultado de um algoritmo de TSP.
 *
 * [rota] lista cada ponto uma única vez, na ordem de visita; o retorno ao
 * primeiro ponto é implícito.
 */
class SolucaoTsp(
    val custo: Long,
    val rota: List<Int>,
    /** Contador próprio do algoritmo: estados, candidatos ou passos processados. */
    val iteracoes: Long = 0L,
) {

    /** A mesma rota, repetindo o ponto inicial no fim (útil para imprimir). */
    val rotaFechada: List<Int> get() = rota + rota.first()

    override fun toString(): String = "custo=$custo rota=${rotaFechada.joinToString(" -> ")}"
}
