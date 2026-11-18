package org.ferreiragn.routelab.domain.algorithm

/**
 * Heurística construtiva: parte de [inicio] e vai sempre ao ponto ainda não visitado
 * mais próximo. O(n²). Em instâncias típicas fica cerca de 25% acima do ótimo.
 *
 * Em caso de empate vence o ponto de menor índice. Em matrizes esparsas pequenas,
 * usa uma busca de reparo ordenada pelo custo quando a escolha gulosa fica presa.
 * Essa busca mantém a restrição de visita única e só aceita um ciclo com arestas existentes.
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

        var falhou = false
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
            if (proximo == -1) {
                falhou = true
                return@repeat
            }
            visitado[proximo] = true
            rota.add(proximo)
        }

        if (!falhou && (n == 1 || distancias.existeAresta(rota.last(), inicio))) {
            return SolucaoTsp(distancias.custoDaRota(rota), rota)
        }
        if (n > LIMITE_REPARO) return null

        val reparada = BuscaDeCiclo(distancias, inicio).encontrar() ?: return null
        return SolucaoTsp(distancias.custoDaRota(reparada), reparada)
    }

    private class BuscaDeCiclo(private val d: MatrizDistancias, private val inicio: Int) {
        private val n = d.tamanho
        private val rota = IntArray(n)
        private val usada = BooleanArray(n)

        fun encontrar(): List<Int>? {
            rota[0] = inicio
            usada[inicio] = true
            return if (visitar(1)) rota.toList() else null
        }

        private fun visitar(posicao: Int): Boolean {
            if (posicao == n) return d.existeAresta(rota[n - 1], inicio)
            val atual = rota[posicao - 1]
            val candidatos = (0 until n)
                .filter { !usada[it] && d.existeAresta(atual, it) }
                .sortedWith(compareBy<Int> { d[atual, it] }.thenBy { it })
            for (proximo in candidatos) {
                usada[proximo] = true
                rota[posicao] = proximo
                if (visitar(posicao + 1)) return true
                usada[proximo] = false
            }
            return false
        }
    }

    private companion object {
        const val LIMITE_REPARO = 18
    }
}
