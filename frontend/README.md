# TODO-List: front-end em Angular

Interface web do TODO-List, integrada por API REST aos back-ends deste repositório: [Spring](../spring/README.md) (padrão) ou [Grails](../README.md).

**Autor:** Guilherme Lima Conte

## O que a aplicação faz

- Mostra na página inicial as tarefas da semana atual, de segunda a domingo.
- Lista todas as tarefas, com filtros por categoria, prioridade e status, e ordenação por prioridade, data ou nome. As escolhas ficam na URL.
- Cria e edita tarefas, com validação enquanto a pessoa digita.
- Conclui e exclui tarefas. A exclusão pede confirmação.
- Avisa o resultado de cada ação, inclusive quando a API está fora do ar.

## Tecnologias

| Tecnologia | Uso |
| --- | --- |
| Angular 22 | framework, com rotas, formulários reativos e cliente HTTP |
| TypeScript 6 | linguagem |
| RxJS | respostas da API como `Observable` |
| CSS puro | visual, sem biblioteca de componentes |
| Vitest com jsdom | testes |

## Padrões

- **Componentes por responsabilidade:** as páginas buscam dados; os componentes de apresentação só recebem dados e avisam eventos.
- **Camada de serviço:** só `TarefaService` e `CategoriaService` conhecem os endereços da API.
- **Injeção de dependências**, inclusive da hora atual, para os testes a fixarem.
- **Binding de dados:** interpolação, propriedades e eventos; `FormControl` nos campos do formulário.
- **Diretivas estruturais:** `@if` e `@for`, a sintaxe atual do Angular, e `*ngTemplateOutlet`.

## Como executar

Requisitos: Node 22.22, 24.15 ou mais novo, e uma das APIs no ar.

```bash
# 1. subir a API, em um terminal (veja spring/README.md)
cd spring
docker compose up -d --wait
./gradlew bootRun

# 2. subir o front-end em http://localhost:4200, em outro terminal, a partir da raiz
cd frontend
npm ci
npm start
```

### Usar a API Grails

Suba a API pelo [README da raiz](../README.md) e troque o endereço em `src/environments/environment.ts`:

```ts
apiUrl: 'http://localhost:8080',
```

As duas APIs só aceitam chamadas de `http://localhost:4200`. Para abrir o front-end em outro endereço, inicie a API com a variável `FRONTEND_URL`; por exemplo, `FRONTEND_URL=http://localhost:4300 ./gradlew bootRun` e `npm start -- --port 4300`.

## Rotas

| Rota | Tela |
| --- | --- |
| `/` | tarefas da semana |
| `/tarefas` | lista com filtros e ordenação |
| `/tarefas/nova` | criação |
| `/tarefas/:id/editar` | edição |

## Testes

```bash
npm test -- --watch=false   # testes, com a API simulada
npm run build               # compila para produção em dist/
npx prettier --check src    # formatação
```

## Estrutura

```
src/
├── environments/    endereço da API
├── styles.css       cores e estilos comuns
├── testes/          apoio aos testes: abre uma rota com a API simulada
└── app/
    ├── pages/       uma pasta por tela
    ├── components/  barra lateral, lista, filtros, mensagem, confirmação e estado de carga
    ├── services/    chamadas à API, estado da lista, mensagens e relógio
    ├── models/      tarefa, categoria e erro da API
    └── utils/       semana, validadores, leitura de erros e foco
```

A especificação e o plano estão em `docs/feature/frontendAngular/`, na raiz do repositório.
