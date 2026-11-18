package org.ferreiragn.routelab.domain.algorithm

/**
 * Melhoria local 2-opt: troca duas arestas da rota por outras duas (invertendo o
 * trecho entre elas) sempre que isso encurta o ciclo, e repete até não haver mais
 * ganho. Desfaz cruzamentos. O(n²) por passada.
 *
 * Como a inversão de um trecho percorre suas arestas ao contrário, o cálculo do
 * ganho só é válido quando a ida custa o mesmo que a volta; por isso exige matriz
 * simétrica. O primeiro ponto da rota permanece onde está.
 */
class DoisOpt : MelhoriaDeRota {

    override val nome: String get() = "2-opt"
    override var iteracoes: Long = 0L
        private set

    override fun melhorar(distancias: MatrizDistancias, rota: List<Int>): List<Int> {
        require(distancias.ehSimetrica) { "O 2-opt exige matriz de distâncias simétrica." }
        val n = rota.size
        iteracoes = 0L
        if (n < 4) return rota

        val t = rota.toIntArray()
        var melhorou = true
        while (melhorou) {
            iteracoes++
            melhorou = false
            for (i in 1 until n - 1) {
                for (j in i + 1 until n) {
                    val a = t[i - 1]
                    val b = t[i]
                    val c = t[j]
                    val e = t[(j + 1) % n]
                    if (!distancias.existeAresta(a, c) || !distancias.existeAresta(b, e)) continue
                    val ganho = distancias[a, b].toLong() + distancias[c, e] -
                        distancias[a, c] - distancias[b, e]
                    if (ganho > 0) {
                        inverter(t, i, j)
                        melhorou = true
                    }
                }
            }
        }
        return t.toList()
    }

    private fun inverter(t: IntArray, de: Int, ate: Int) {
        var l = de
        var r = ate
        while (l < r) {
            val tmp = t[l]; t[l] = t[r]; t[r] = tmp
            l++; r--
        }
    }
}
