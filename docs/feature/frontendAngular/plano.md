# Plano: front-end em Angular integrado à API

Implementa `docs/feature/frontendAngular/spec.md` na branch `feature/frontendAngular`. Os códigos `RN-xx` e `CA-xx` são da spec.

Situação: **concluído**, no modo direto. CA-01 a CA-11 têm teste automatizado; CA-10 com a API de verdade, CA-12, CA-13 e CA-14 foram verificados no Chrome, a partir de um clone limpo da branch.

## Como trabalhar

- Commits pelo `AUTOMACAO-TICKET.md`, modo passo a passo: mostro cada tarefa e, com o "ok", faço commit e push. "Segue direto" dispensa a espera.
- Mensagens no padrão deste repositório (`feat: ...`), sem ID de ticket e sem `Co-Authored-By`. PR e merge só com pedido próprio.
- Teste antes do código: escrevo, vejo falhar, implemento, vejo passar.
- Por tarefa, rodo os testes do que ela altera; no front-end, também a formatação (`prettier --check`) e o build. As suítes completas das duas APIs rodam na T8.
- Dúvida ou divergência da spec: paro e pergunto.

## Decisões de implementação

| Tema | Decisão |
| --- | --- |
| Versões | Angular 22.3, TypeScript 6.0, RxJS 7.8, Vitest 5 com jsdom, Node 24 e npm. O `package-lock.json` é versionado |
| Linha de base | projeto descartável gerado pelo Angular CLI 22.3.2: testes e build passaram, sem vulnerabilidades no `npm audit` |
| CORS no Spring | `CorsConfig` com `WebMvcConfigurer`. Verificado em cópia descartável |
| CORS no Grails | suporte nativo, em `application.yml`. Verificado em cópia descartável, inclusive com `FRONTEND_URL`. A origem precisa ser um valor simples: dentro de uma lista YAML a variável não é resolvida, e toda origem é recusada |
| Endereço da API | `src/environments/environment.ts` |
| Estado | signals nos componentes; services sem cache, a API é a fonte dos dados |
| Hora atual | função injetável, para os testes fixarem a data |
| Confirmação de exclusão | elemento `<dialog>` nativo, que já cuida do foco e do Esc |
| Fonte | a do sistema, sem baixar nada da internet |
| Nomes | código em português, como no resto do repositório; campos da tarefa em inglês, como no JSON |

## Estrutura ao final

```
frontend/
├── angular.json, package.json, package-lock.json, tsconfig*.json
├── README.md
└── src/
    ├── environments/environment.ts   # endereço da API
    ├── styles.css                    # cores, espaços e estilos comuns
    └── app/
        ├── app.ts, app.config.ts, app.routes.ts
        ├── models/        # Tarefa, Categoria, ErroApi
        ├── services/      # TarefaService, CategoriaService, MensagemService, relógio
        ├── utils/         # semana atual, validadores, leitura do erro da API
        ├── components/    # barra-lateral, lista-tarefas, filtros-tarefas, mensagem, confirmacao
        └── pages/         # inicio, tarefas, formulario-tarefa, nao-encontrada
```

Cada teste fica ao lado do arquivo que testa (`*.spec.ts`), o padrão do Angular.

## Tarefas

### T1. CORS nas duas APIs

- **O que:** aceitar a origem do front-end, configurável por `FRONTEND_URL` (RN-13).
- **Arquivos:** `grails-app/conf/application.yml`, `CorsConfig.java` e uma `CorsApiSpec` em cada versão.
- **Validação:** CA-11 por HTTP real: consulta prévia e requisição comum, de origem aceita e recusada, e cabeçalho presente também no 404. Specs de API já existentes das duas versões.
- **Commit:** `feat: libera o CORS para o front-end`

### T2. Base do front-end

- **O que:** projeto em `frontend/`, rotas, barra lateral, estilos comuns e página "não encontrada". As páginas ainda sem conteúdo são substituídas nas tarefas seguintes.
- **Validação:** testes da navegação e do destaque da rota atual; conferência em 375 px e em tela larga.
- **Commit:** `feat: adiciona a base do front-end em Angular`

### T3. Comunicação com a API

- **O que:** models, `TarefaService`, `CategoriaService`, leitura dos erros e área de mensagens (RN-09, RN-10, RN-12).
- **Validação:** testes com `HttpTestingController`: verbo, endereço, parâmetros e corpo de cada operação; tradução de 400, 404, 422, 500 e falta de conexão.
- **Commit:** `feat: adiciona os serviços de comunicação com a API`

### T4. Página inicial

- **O que:** cálculo da semana e lista de tarefas, com carregamento, lista vazia, "Vencida" e tentar de novo (RN-01, RN-09 a RN-11).
- **Validação:** testes de CA-01, CA-02 e CA-10.
- **Commit:** `feat: adiciona a página inicial com as tarefas da semana`

### T5. Lista com filtros e ordenação

- **O que:** página `/tarefas`, com as escolhas guardadas na URL (RN-02, RN-03).
- **Validação:** testes de CA-03, do filtro sem resultado e do parâmetro inválido na URL.
- **Commit:** `feat: adiciona a lista com filtros e ordenação`

### T6. Criar e editar

- **O que:** formulário único com `FormControl`, validação em tempo real e erros 422 no campo (RN-04 a RN-06, RN-10, RN-11).
- **Validação:** testes dos validadores e de CA-04 a CA-07.
- **Commit:** `feat: adiciona o formulário de tarefas`

### T7. Concluir e excluir

- **O que:** ações na página inicial e na lista, com confirmação antes de excluir (RN-07, RN-08, RN-11).
- **Validação:** testes de CA-08, CA-09, do 404 e da lista recarregada com filtro ativo.
- **Commit:** `feat: permite concluir e excluir tarefas`

### T8. Integração, documentação e regressão

- **O que:** conferência no navegador com as APIs de verdade; `frontend/README.md` com o nome do autor, tecnologias, padrões e execução; `README.md` da raiz, `spring/README.md` e `AGENTS.md` atualizados.
- **Validação:** suítes completas do front-end, do Spring e do Grails; CA-10 e CA-12 com a API de verdade; CA-13 por teclado e em 375 px; CA-14 em clone limpo; repasse de todos os critérios; diff sem arquivo fora do escopo.
- **Commit:** `docs: documenta o front-end em Angular`

## Registro de desvios

- `ListagemTarefas`, um service por página, guarda o estado da lista e as ações de concluir e excluir, para a página inicial e a lista não repetirem o código.
- Componente `estado-carga` a mais, para o carregamento e o "Tentar de novo".
- "Tarefas carregadas" some em 3 segundos e não substitui o resultado de uma ação, que fica 6 segundos.
- Lista vazia sem nenhum filtro convida a criar uma tarefa, em vez de oferecer "Limpar filtros".
- Os testes simulam a abertura do `<dialog>`, que o jsdom não implementa. Foco e Esc foram verificados no Chrome.
- Na verificação do CA-12, o Grails rodou na porta 8090, porque a 8080 estava ocupada na máquina.
