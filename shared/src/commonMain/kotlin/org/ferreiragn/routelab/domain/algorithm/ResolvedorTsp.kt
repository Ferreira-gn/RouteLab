package org.ferreiragn.routelab.domain.algorithm

/** Contrato comum a todos os algoritmos que constroem uma rota do zero. */
interface ResolvedorTsp {
    val nome: String

    /**
     * Devolve a rota encontrada ou `null` quando não existe ciclo que use apenas
     * ligações existentes (só pode acontecer em matrizes com [MatrizDistancias.SEM_ARESTA]).
     *
     * @throws IllegalArgumentException se a entrada ultrapassa o limite do algoritmo.
     */
    fun resolver(distancias: MatrizDistancias): SolucaoTsp?
}

/** Contrato dos algoritmos que partem de uma rota pronta e tentam encurtá-la. */
interface MelhoriaDeRota {
    val nome: String
    val iteracoes: Long
    fun melhorar(distancias: MatrizDistancias, rota: List<Int>): List<Int>
}
