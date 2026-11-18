# RouteLab

MVP desktop em Kotlin + Compose Multiplatform para explorar rotas do Homem-Aranha em um cenário sintético reproduzível.

O MVP permite selecionar alertas no mapa, escolher entre Vizinho mais próximo, Vizinho + 2-opt, Força bruta e Held-Karp, calcular a rota e visualizar o caminho viário expandido. Os algoritmos recebem uma matriz de custos derivada do menor caminho no grafo sintético; a rota é validada antes de ser exibida.

O menu **Mapas** oferece três cenários reproduzíveis: o grafo de referência com 5 pontos, o grafo de referência com 18 pontos e a carta urbana sintética ampla. A troca de cenário recria a seleção de alertas e limpa qualquer rota calculada no mapa anterior; os dois primeiros usam uma apresentação neutra de grafo para facilitar a leitura da instância.

Na seção **Informações**, o switch “Montar tabela com Dijkstra” permite comparar duas preparações da instância TSP na carta urbana. Ativado, o RouteLab calcula o menor caminho viário entre cada par de paradas e preserva os trechos para reconstrução da rota. Desativado, a tabela considera somente arestas diretas entre as paradas. Os mapas de referência com 5 e 18 pontos usam suas arestas diretas e têm ciclos hamiltonianos; nesses mapas o switch fica desabilitado. O Vizinho Mais Próximo possui um reparo limitado para encontrar o ciclo sem repetir paradas quando a decisão gulosa inicial fica presa.

## Executar

```bash
./gradlew :desktopApp:run
```

## Testar

```bash
./gradlew :shared:jvmTest
```

O cenário atual é sintético e não representa a geografia real de Nova York. A cidade fictícia possui mais de 100 pontos gerados com semente fixa, muitos acessos sem saída (logo, o grafo não é hamiltoniano), zonas urbanas, parques, uma baía e um rio. Todos os pontos, exceto a base, são alertas comuns que podem ser selecionados e removidos. A camada visual é uma composição original inspirada em mapas urbanos, sem dados geográficos reais.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Desktop app:
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
  - Standard run: `./gradlew :desktopApp:run`

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Desktop tests: `./gradlew :shared:jvmTest`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
