# ShowCase

[![Android CI](https://github.com/NavarrosDev/ShowCase-Agi/actions/workflows/android-ci.yml/badge.svg)](https://github.com/NavarrosDev/ShowCase-Agi/actions/workflows/android-ci.yml)

Aplicativo Android que consome a [API pública do TVmaze](https://www.tvmaze.com/api) para listar programas de TV e exibir os detalhes de cada um.

<p align="center">
  <img src="docs/screenshots/lista.png" width="240" alt="Lista de programas" />
  <img src="docs/screenshots/detalhes.png" width="240" alt="Detalhes de um programa" />
  <img src="docs/screenshots/erro.png" width="240" alt="Estado de erro sem conexão" />
</p>

## Funcionalidades

**Lista de programas**
- Busca os programas em `GET https://api.tvmaze.com/search/shows?q=postman`
- Exibe nome e imagem de cada programa
- Estados de carregamento, erro (com "Tentar novamente") e lista vazia
- Navega para os detalhes ao tocar em um item

**Detalhes do programa**
- Nome, imagem, sinopse e link da página no TVmaze
- Sinopse em HTML convertida para texto formatado (negrito, itálico e parágrafos)
- Botão **Mais informações**, que abre a página no navegador do dispositivo
- Tratamento de campos ausentes (imagem, sinopse e link)
- Retorno para a lista pela seta da barra superior ou pelo botão voltar do sistema

## Stack

| Tecnologia | Uso | Por que |
|---|---|---|
| **Kotlin** | Linguagem | Requisito do projeto |
| **Jetpack Compose** + Material 3 | Interface | UI declarativa, com previews e componentes reutilizáveis |
| **MVVM** + `StateFlow` | Arquitetura e estado | A ViewModel expõe um estado imutável e a UI apenas o observa |
| **Coroutines** | Assincronismo | Chamadas de rede com `suspend`, canceladas automaticamente com o `viewModelScope` |
| **Hilt** (Dagger 2) | Injeção de dependência | Valida o grafo **em tempo de compilação** e integra com ViewModel e `SavedStateHandle` |
| **Retrofit** + **OkHttp** | Rede | Contrato REST como interface, suporte nativo a `suspend`, timeouts e log HTTP (apenas em debug) |
| **kotlinx.serialization** | Parse de JSON | Sem reflexão, respeita nulabilidade e valores padrão do Kotlin; também é usado nas rotas de navegação |
| **Coil 3** | Imagens | Feita para Compose e Coroutines, com cache em memória e disco |
| **Navigation Compose** | Navegação | Rotas type-safe (classes em vez de strings) |
| **JUnit 4**, **MockK**, **kotlinx-coroutines-test** | Testes | Mocks de funções `suspend` e controle do tempo virtual das coroutines |

## Arquitetura

O projeto segue **MVVM** com separação em camadas inspirada em **Clean Architecture**:

```mermaid
flowchart LR
    UI["ui<br/>Compose + ViewModel"] --> DOMAIN["domain<br/>modelos, contrato do repositório, use cases"]
    DATA["data<br/>Retrofit, DTOs, mapper, repositório"] --> DOMAIN
    DI["di<br/>módulos Hilt"] -.-> DATA
```

A camada `domain` não depende de nenhuma outra, nem do Android. `ui` e `data` dependem dela. A interface `TvShowRepository` fica no domínio e a implementação em `data`, ligadas pelo Hilt (inversão de dependência).

```
com.navarro.showcase
├── data
│   ├── mapper/          DTO → modelo de domínio
│   ├── remote/api/      interface Retrofit (TvMazeApi)
│   ├── remote/dto/      espelho do JSON da API
│   └── repository/      implementação do repositório, com cache e tradução de erros
├── di/                  módulos Hilt (rede e repositório)
├── domain
│   ├── model/           TvShow e ShowError
│   ├── repository/      contrato do repositório
│   └── usecase/         SearchShowsUseCase, GetShowDetailsUseCase
└── ui
    ├── common/          mapeamento de erro → mensagem, abertura de URL
    ├── components/      componentes reutilizáveis (loading, erro, mensagem, pôster)
    ├── navigation/      rotas e NavHost
    ├── showlist/        tela de lista (UiState, ViewModel, Screen)
    └── showdetail/      tela de detalhes (UiState, ViewModel, Screen)
```

### Fluxo de dados

```
TvMazeApi ──DTO──► Repository ──Result<TvShow>──► UseCase ──► ViewModel ──StateFlow<UiState>──► Screen
                                                                   ▲                              │
                                                                   └────────── eventos (retry) ───┘
```

- O **repositório nunca lança exceção**: devolve `Result`, e as exceções técnicas são traduzidas para erros do domínio (`ShowError`): `IOException` → `NoConnection`, HTTP 404 → `NotFound`, outros HTTP → `Server`, demais → `Unknown`. A `CancellationException` é relançada, para não quebrar o cancelamento das coroutines.
- Cada tela tem um **`UiState` selado** (`Loading`, `Success`, `Empty`, `Error`). Assim, estados contraditórios não podem existir e o compilador exige que a UI trate todos os casos.
- A ViewModel expõe o estado apenas como `StateFlow` (somente leitura). A UI envia eventos (`retry()`) e nunca altera o estado diretamente.

## Decisões técnicas

### Navigation Compose em vez de Fragments
O app usa **uma única Activity** com **Navigation Compose**, o padrão recomendado atualmente para apps 100% Compose. Hospedar telas Compose dentro de Fragments adicionaria uma camada de interoperabilidade (`ComposeView`) sem benefício funcional para este escopo.

Os conceitos que os Fragments representam continuam presentes: cada destino de navegação (`NavBackStackEntry`) tem **ciclo de vida próprio**, `ViewModelStore` próprio e `SavedStateHandle` próprio, e o projeto usa esse ciclo de vida diretamente (veja abaixo).

### Ciclo de vida
- **Rotação de tela**: a ViewModel sobrevive à recriação da Activity, e a busca acontece uma única vez, no `init`. Ao girar a tela, o último estado é reaproveitado sem nova requisição (verificado no log HTTP).
- **Coleta consciente do ciclo de vida**: `collectAsStateWithLifecycle()` interrompe a coleta do `StateFlow` quando o app vai para background.
- **Morte do processo**: a tela de detalhes recebe apenas o `id` do programa pela rota, que é salvo no `SavedStateHandle`. Se o sistema encerrar o processo, a tela se recupera buscando o programa em `GET /shows/{id}`.
- **Cliques duplos**: a navegação só acontece se o destino atual estiver em `RESUMED`, o que evita abrir duas telas de detalhes ou remover a lista ao tocar duas vezes em "voltar".
- **Cancelamento**: ao sair de uma tela, o `viewModelScope` cancela a requisição em andamento.

### Detalhes recebem só o `id` + cache em memória
Passar o objeto inteiro entre telas é um antipadrão (limite de tamanho do `Bundle`) e não sobrevive à morte do processo. Por isso a rota carrega apenas o `id`. Para que a tela abra instantaneamente, o repositório (singleton) guarda em memória os programas da busca, e a tela de detalhes só consulta a API quando o cache está vazio.

### Campos opcionais
- **DTO**: campos opcionais são anuláveis e têm valor padrão, então o parse não quebra se a chave vier `null` ou ausente.
- **Mapper**: textos vazios ou em branco viram `null`; a imagem `medium` tem a `original` como alternativa.
- **UI**: sem imagem, é exibido um placeholder com a inicial do nome; sem sinopse, a mensagem "Sinopse não disponível."; sem link, a seção e o botão não aparecem.

### Sinopse em HTML
`AnnotatedString.fromHtml` (nativo do Compose) converte as tags em estilos reais, preservando negrito e itálico, em vez de exibir o HTML cru ou remover as tags com regex.

### Acessibilidade e UX
- Indicador de carregamento com descrição para o TalkBack
- Itens da lista com rótulo de ação ("ver detalhes")
- Títulos de seção marcados como `heading`, para navegação por leitor de tela
- Imagens decorativas sem descrição, para evitar leitura duplicada do nome
- Mensagens de erro específicas por tipo de falha
- Largura máxima de conteúdo nos detalhes, para melhor leitura em paisagem e tablets
- Snackbar quando não há navegador instalado, em vez de crash

## Como executar

**Requisitos:** Android Studio compatível com o Android Gradle Plugin 9.5 e um dispositivo ou emulador com Android 8.0 (API 26) ou superior. O JDK necessário para o Gradle é provisionado automaticamente (Gradle toolchains).

```bash
git clone https://github.com/NavarrosDev/ShowCase-Agi.git
cd ShowCase

./gradlew installDebug       # instala no dispositivo/emulador conectado
./gradlew testDebugUnitTest  # executa os testes unitários
```

Ou abra o projeto no Android Studio, aguarde o *Gradle Sync* e execute a configuração `app`.

## Testes automatizados

22 testes unitários (JUnit 4 + MockK + kotlinx-coroutines-test):

| Classe | O que cobre |
|---|---|
| `ShowListViewModelTest` | Estados `Loading` → `Success` / `Empty` / `Error`; conversão de falhas inesperadas; retry após erro; retry ignorado durante carregamento em andamento; termo de busca |
| `ShowMapperTest` | Mapeamento completo; fallback da imagem `original`; campos ausentes e em branco viram `null`; `trim` do nome; ordem da lista |
| `TvShowRepositoryImplTest` | Busca com sucesso; detalhes servidos pelo cache sem nova requisição; busca na API quando fora do cache; tradução de `IOException`, HTTP 404, HTTP 500 e erros inesperados; `CancellationException` não convertida em erro |

Para validar que os testes detectam regressões, três bugs foram introduzidos de propósito (remover o tratamento de `CancellationException`, remover o estado `Empty` e remover a proteção contra carregamentos paralelos). Os três foram detectados pelos testes correspondentes.

## Integração contínua

O workflow [`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml) roda no GitHub Actions a cada push e pull request na `main`:

1. **Testes unitários**: `./gradlew testDebugUnitTest`
2. **Lint**: `./gradlew lintDebug` (falha o build se houver erros)
3. **Build**: `./gradlew assembleDebug`

Os relatórios de testes e de lint e o APK de debug ficam disponíveis como *artifacts* de cada execução. Execuções antigas da mesma branch são canceladas quando um novo push chega.

## Testes manuais

Executados em emulador **Medium Phone, Android 16 (API 36)**. O estado de carregamento é coberto pelos testes automatizados.

```gherkin
Funcionalidade: Lista de programas de TV

  Cenário: Carregar a lista com conexão
    Dado que o dispositivo está conectado à internet
    Quando o usuário abre o aplicativo
    Então a lista de programas aparece com nome e imagem
```
- **Esperado:** lista com os programas retornados pela API.
- **Observado:** ✅ 10 programas exibidos com nome e imagem.

```gherkin
  Cenário: Falha de conexão e nova tentativa
    Dado que o Wi-Fi e os dados móveis estão desligados
    Quando o usuário abre o aplicativo
    Então é exibida a mensagem "Sem conexão com a internet. Verifique sua rede e tente novamente."
    E o botão "Tentar novamente" é exibido
    Quando o usuário religa a conexão e toca em "Tentar novamente"
    Então a lista de programas é carregada
```
- **Esperado:** mensagem de erro com opção de nova tentativa e lista carregada após religar a rede.
- **Observado:** ✅ Mensagem e botão exibidos; após religar a rede e tocar no botão, a lista carregou (`GET /search/shows` → `200`).

```gherkin
  Cenário: Rotação de tela não repete a requisição
    Dado que a lista de programas foi carregada
    Quando o usuário gira o dispositivo para paisagem e de volta para retrato
    Então a lista continua exibida
    E nenhuma nova requisição é feita à API
```
- **Esperado:** estado preservado, sem nova chamada de rede.
- **Observado:** ✅ Lista preservada; o log HTTP registrou apenas 1 requisição.

```gherkin
Funcionalidade: Detalhes do programa

  Cenário: Abrir os detalhes de um programa
    Dado que a lista de programas foi carregada
    Quando o usuário toca em "Postman Pat"
    Então a tela de detalhes exibe imagem, nome, sinopse formatada e link do TVmaze
    E o botão "Mais informações" é exibido
```
- **Esperado:** detalhes completos, com o HTML da sinopse legível.
- **Observado:** ✅ Todas as informações exibidas; `<b>Postman Pat</b>` renderizado em negrito, sem tags visíveis; nenhuma requisição adicional (dados servidos pelo cache).

```gherkin
  Cenário: Voltar para a lista
    Dado que o usuário está na tela de detalhes
    Quando toca na seta de voltar
    Então a lista de programas é exibida novamente, sem recarregar
```
- **Esperado:** retorno à lista com o estado preservado.
- **Observado:** ✅ Lista exibida imediatamente, com os itens já carregados.

```gherkin
  Cenário: Toque duplo em um item da lista
    Dado que a lista de programas foi carregada
    Quando o usuário toca duas vezes rapidamente no mesmo item
    E depois pressiona voltar uma única vez
    Então a lista de programas é exibida
```
- **Esperado:** apenas uma tela de detalhes empilhada.
- **Observado:** ✅ Um único "voltar" retornou à lista.

```gherkin
  Cenário: Recuperação após o sistema encerrar o processo
    Dado que o usuário está nos detalhes de "Postman Pat"
    E o aplicativo foi para segundo plano
    Quando o sistema encerra o processo do aplicativo
    E o usuário retorna ao aplicativo
    Então a tela de detalhes de "Postman Pat" é restaurada
```
- **Esperado:** a tela se recupera a partir do `id` salvo no `SavedStateHandle`.
- **Observado:** ✅ Detalhes restaurados; com o cache vazio, o app buscou `GET /shows/9551`.

```gherkin
  Cenário: Abrir a página no navegador
    Dado que o usuário está nos detalhes de um programa
    Quando toca em "Mais informações"
    Então o navegador do dispositivo é aberto com a página do programa no TVmaze
```
- **Esperado:** navegador aberto na URL do programa.
- **Observado:** ⚠️ A `Intent` abriu o Chrome com a URL correta (`https://www.tvmaze.com/shows/9551/postman-pat`), mas o Chrome do emulador encerrou o processo de renderização ao carregar a página. O mesmo ocorreu ao abrir a URL, e também `https://example.com`, diretamente pelo sistema, sem o app, o que indica uma falha do Chrome nessa imagem de emulador, e não do aplicativo.

## Melhorias futuras

- Testes da `ShowDetailViewModel` com Robolectric (o `SavedStateHandle.toRoute()` depende de classes do Android)
- Testes de UI com Compose Testing / Espresso
- Monitoramento de falhas com Firebase Crashlytics
- Campo de busca para outros termos e cache persistente com Room
