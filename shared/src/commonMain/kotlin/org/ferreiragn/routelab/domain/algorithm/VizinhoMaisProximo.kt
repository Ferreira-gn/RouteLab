package org.ferreiragn.routelab.domain.algorithm

/**
 * Heurística construtiva: parte de [inicio] e vai sempre ao ponto ainda não visitado
 * mais próximo. O(n²). Em instâncias típicas fica cerca de 25% acima do ótimo.
 *
 * Em caso de empate vence o ponto de menor índice. Devolve `null` se ficar preso
 * (sem ligação existente para nenhum ponto não visitado) ou se não puder fechar o ciclo.
 */
class VizinhoMaisProximo(private val inicio: Int = 0) : ResolvedorTsp {

    override val nome: String get() = "Vizinho mais próximo"

    override fun resolver(distancias: MatrizDistancias): SolucaoTsp? {
        val n = distancias.tamanho
        require(inicio in 0 until n) { "Ponto inicial $inicio fora da matriz de tamanho $n." }

        val visitado = BooleanArray(n)
        val rota = ArrayList<Int>(n)
        rota.add(inicio)
        visitado[inicio] = true

        repeat(n - 1) {
            val atual = rota.last()
            var proximo = -1
            var menor = Int.MAX_VALUE
            for (c in 0 until n) {
                if (visitado[c] || !distancias.existeAresta(atual, c)) continue
                if (distancias[atual, c] < menor) {
                    menor = distancias[atual, c]
                    proximo = c
                }
            }
            if (proximo == -1) return null
            visitado[proximo] = true
            rota.add(proximo)
        }

        if (n > 1 && !distancias.existeAresta(rota.last(), inicio)) return null
        return SolucaoTsp(distancias.custoDaRota(rota), rota)
    }
}
