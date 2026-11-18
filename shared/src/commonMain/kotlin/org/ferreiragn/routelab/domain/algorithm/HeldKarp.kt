package org.ferreiragn.routelab.domain.algorithm

import org.ferreiragn.routelab.domain.algorithm.MatrizDistancias.Companion.SEM_ARESTA

/**
 * Held-Karp (programação dinâmica sobre subconjuntos). Exato, O(n² · 2ⁿ) em tempo
 * e O(n · 2ⁿ) em memória.
 *
 * Estado: `dp[S][j]` = menor custo de sair do ponto 0, visitar exatamente os pontos
 * de S e terminar em j. S é uma máscara de bits sobre os pontos 1..n-1 (o ponto 0
 * é sempre o início e não entra na máscara).
 *
 * Os custos acumulados são guardados em Int; funciona enquanto o custo total da
 * melhor rota ficar abaixo de [SEM_ARESTA] (cerca de 536 milhões).
 *
 * @param limiteDeCidades com 22 pontos a tabela ocupa cerca de 370 MB.
 */
class HeldKarp(private val limiteDeCidades: Int = 22) : ResolvedorTsp {

    override val nome: String get() = "Held-Karp"

    override fun resolver(distancias: MatrizDistancias): SolucaoTsp? {
        val n = distancias.tamanho
        if (n > limiteDeCidades) {
            throw LimiteComputacionalException("Held-Karp limitado a $limiteDeCidades pontos (recebeu $n).")
        }
        if (n == 1) return SolucaoTsp(0L, listOf(0))

        val d = distancias
        val k = n - 1                    // pontos 1..n-1 viram os bits 0..k-1
        val total = 1 shl k
        val dp = IntArray(total * k) { SEM_ARESTA }
        var iteracoes = 0L

        for (j in 0 until k) {
            if (d.existeAresta(0, j + 1)) dp[(1 shl j) * k + j] = d[0, j + 1]
        }

        // Processar as máscaras em ordem crescente garante que dp[S] já está final
        // quando é usado, pois toda transição vai para uma máscara maior.
        for (mask in 1 until total) {
            for (j in 0 until k) {
                iteracoes++
                if (mask and (1 shl j) == 0) continue
                val atual = dp[mask * k + j]
                if (atual >= SEM_ARESTA) continue
                for (p in 0 until k) {
                    if (mask and (1 shl p) != 0) continue
                    if (!d.existeAresta(j + 1, p + 1)) continue
                    val novo = atual + d[j + 1, p + 1]
                    val indice = (mask or (1 shl p)) * k + p
                    if (novo < dp[indice]) dp[indice] = novo
                }
            }
        }

        // Fecha o ciclo voltando ao ponto 0.
        val completo = total - 1
        var melhorCusto = Long.MAX_VALUE
        var ultimo = -1
        for (j in 0 until k) {
            val ate = dp[completo * k + j]
            if (ate >= SEM_ARESTA || !d.existeAresta(j + 1, 0)) continue
            val custo = ate.toLong() + d[j + 1, 0]
            if (custo < melhorCusto) {
                melhorCusto = custo
                ultimo = j
            }
        }
        if (ultimo == -1) return null    // não existe ciclo hamiltoniano

        // Reconstrução sem tabela de predecessores: procura qual ponto anterior
        // explica o valor guardado em cada estado.
        val reversa = ArrayList<Int>(n)
        var mask = completo
        var j = ultimo
        while (true) {
            reversa.add(j + 1)
            val anterior = mask xor (1 shl j)
            if (anterior == 0) break
            val alvo = dp[mask * k + j]
            var escolhido = -1
            for (i in 0 until k) {
                if (anterior and (1 shl i) == 0) continue
                val valor = dp[anterior * k + i]
                if (valor < SEM_ARESTA && d.existeAresta(i + 1, j + 1) && valor + d[i + 1, j + 1] == alvo) {
                    escolhido = i
                    break
                }
            }
            check(escolhido != -1) { "Falha ao reconstruir a rota do Held-Karp." }
            mask = anterior
            j = escolhido
        }
        reversa.add(0)
        reversa.reverse()
        return SolucaoTsp(melhorCusto, reversa, iteracoes)
    }
}
