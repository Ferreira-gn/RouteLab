package org.ferreiragn.routelab.domain.algorithm

/**
 * Força bruta: examina todas as ordens possíveis de visita, fixando o ponto 0 como
 * partida, e fica com a mais curta. Complexidade O((n-1)!).
 *
 * @param limiteDeCidades proteção contra entradas que levariam tempo absurdo.
 * @param usarPoda quando verdadeiro, abandona um trecho assim que ele já é pior que a
 *        melhor rota completa (a versão "comum" não poda).
 */
class ForcaBruta(
    private val limiteDeCidades: Int = 12,
    private val usarPoda: Boolean = false,
) : ResolvedorTsp {

    override val nome: String get() = if (usarPoda) "Força bruta com poda" else "Força bruta"

    override fun resolver(distancias: MatrizDistancias): SolucaoTsp? {
        val n = distancias.tamanho
        if (n > limiteDeCidades) {
            throw LimiteComputacionalException("Força bruta limitada a $limiteDeCidades pontos (recebeu $n).")
        }
        if (n == 1) return SolucaoTsp(0L, listOf(0))
        return Busca(distancias, usarPoda).executar()
    }

    private class Busca(private val d: MatrizDistancias, private val poda: Boolean) {
        private val n = d.tamanho
        private val rota = IntArray(n)
        private val usada = BooleanArray(n)
        private var melhorCusto = Long.MAX_VALUE
        private var melhorRota: IntArray? = null
        private var iteracoes = 0L

        fun executar(): SolucaoTsp? {
            rota[0] = 0
            usada[0] = true
            visitar(posicao = 1, custoParcial = 0L)
            val encontrada = melhorRota ?: return null
            return SolucaoTsp(melhorCusto, encontrada.toList(), iteracoes)
        }

        private fun visitar(posicao: Int, custoParcial: Long) {
            iteracoes++
            if (poda && custoParcial >= melhorCusto) return

            if (posicao == n) {
                val ultimo = rota[n - 1]
                if (!d.existeAresta(ultimo, 0)) return
                val total = custoParcial + d[ultimo, 0]
                if (total < melhorCusto) {
                    melhorCusto = total
                    melhorRota = rota.copyOf()
                }
                return
            }

            val atual = rota[posicao - 1]
            for (proximo in 1 until n) {
                if (usada[proximo] || !d.existeAresta(atual, proximo)) continue
                usada[proximo] = true
                rota[posicao] = proximo
                visitar(posicao + 1, custoParcial + d[atual, proximo])
                usada[proximo] = false
            }
        }
    }
}
