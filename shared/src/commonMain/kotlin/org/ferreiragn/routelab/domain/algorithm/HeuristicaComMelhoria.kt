package org.ferreiragn.routelab.domain.algorithm

/**
 * Composição: um [ResolvedorTsp] que constrói a rota inicial e uma [MelhoriaDeRota]
 * que a refina. Nenhum dos dois conhece o outro, então qualquer combinação funciona:
 *
 *     HeuristicaComMelhoria(VizinhoMaisProximo(), DoisOpt())
 */
class HeuristicaComMelhoria(
    private val construtor: ResolvedorTsp,
    private val melhoria: MelhoriaDeRota,
) : ResolvedorTsp {

    override val nome: String get() = "${construtor.nome} + ${melhoria.nome}"

    override fun resolver(distancias: MatrizDistancias): SolucaoTsp? {
        val inicial = construtor.resolver(distancias) ?: return null
        val rota = melhoria.melhorar(distancias, inicial.rota)
        if (!distancias.rotaEhCiclo(rota)) return inicial
        return SolucaoTsp(distancias.custoDaRota(rota), rota, inicial.iteracoes + melhoria.iteracoes)
    }
}
