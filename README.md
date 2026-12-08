# Trip Expenses

Aplicativo Android para controlar gastos de viagem em moedas estrangeiras e ver quanto cada um custa na moeda de casa (BRL por padrão, podendo ser trocada).

## Funcionalidades

- Listar, adicionar e excluir gastos
- Detalhes do gasto com valor, cotação, total convertido, data e observação opcional
- Lista de moedas e cotações vindas da [API Frankfurter](https://frankfurter.dev)
- Escolha da moeda de casa no topo da lista; todos os gastos são reconvertidos usando a cotação da data de cada um
- Indicação de carregamento, erro e lista vazia
- Gastos salvos no próprio aparelho

## Tecnologias

- Kotlin e Jetpack Compose
- Navigation 3 com uma única Activity
- ViewModel, StateFlow e Coroutines
- Retrofit
- kotlinx.serialization
- DataStore

## Estrutura do projeto

- `domain`: modelos do app
- `data`: repositórios, API (`remote`) e formato de armazenamento (`local`)
- `ui`: telas e ViewModels
- `navigation`: rotas e navegação entre as telas

## Pré-requisitos

- Android Studio 2026.2 ou mais recente
- Android SDK Platform 37
- Emulador ou aparelho com Android 8.0 (API 26) ou superior
- Conexão com a internet

Não é necessária chave de API nem configuração adicional.

## Como compilar e executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/SavioDec/tripexpenses.git
   ```
2. Abra a pasta `tripexpenses` no Android Studio.
3. Aguarde a sincronização do Gradle terminar.
4. Selecione um emulador ou aparelho e clique em **Run**.

O aplicativo começa com a lista vazia. Toque em **+** para adicionar o primeiro gasto.
