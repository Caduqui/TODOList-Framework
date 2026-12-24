# Spec: back-end em Grails com API REST

Branch: `feature/backendGrails` · Escopo: o repositório inteiro, que passa a conter só o back-end em Grails.

Situação: **aprovada**, em implementação. Plano em `docs/feature/backendGrails/plano.md`.

## 1. Contexto e objetivo

Hoje o back-end é um CLI em Java puro, com os dados só em memória, e nenhum cliente consegue acessá-lo de fora do terminal. O desafio pede o back-end do TODO-List em Grails, com o CRUD de tarefas em endpoints REST e persistência pelo GORM.

Caso de uso de referência: Sandubinha abre a página inicial e o front-end busca as tarefas na API, em diferentes ordenações. Depois ele cria, conclui e exclui tarefas, e cada ação vira uma requisição ao back-end. O front-end não faz parte desta entrega: a API é exercida por testes e por `curl`.

### O que é comunicação cliente/servidor

| Funcionalidade atual | Requisição ao servidor | Nesta entrega |
| --- | --- | --- |
| Listar, filtrar e ordenar tarefas | sim | sim |
| Criar, editar e remover tarefa | sim | sim |
| Mudar o status (concluir) | sim | sim |
| Listar categorias | sim | sim |
| Adicionar, listar e excluir alarmes | sim | não |
| Status de várias tarefas de uma vez | sim, uma requisição por tarefa | pelo endpoint de alteração parcial |
| Avisos no Telegram | não, é tarefa interna do servidor | não |
| Validação de formulário, seleção de cards, modais | não, ocorre no navegador | não |

## 2. Contrato da API

JSON em UTF-8, nas requisições com corpo e em todas as respostas com corpo.

| Método e rota | Ação | Sucesso | Erros |
| --- | --- | --- | --- |
| `GET /tarefas` | lista, com filtros e ordenação | 200 | 400 |
| `GET /tarefas/{id}` | busca uma tarefa | 200 | 404 |
| `POST /tarefas` | cria | 201, com a tarefa e o cabeçalho `Location` | 400, 422 |
| `PUT /tarefas/{id}` | substitui todos os campos editáveis | 200, com a tarefa | 400, 404, 422 |
| `PATCH /tarefas/{id}` | altera só os campos enviados | 200, com a tarefa | 400, 404, 422 |
| `DELETE /tarefas/{id}` | exclui | 204, sem corpo | 404 |
| `GET /categorias` | lista as categorias cadastradas | 200 | — |

O enunciado cita `GET /tarefas/List` e `POST /tarefa/Save` como exemplo. A API usa `GET /tarefas` e `POST /tarefas`, porque em REST o verbo HTTP já indica a ação e o recurso tem um nome só.

### Tarefa

```json
{
  "id": 1,
  "name": "Certificado de curso",
  "description": "Entregar o certificado",
  "date": "2026-12-29T18:00",
  "priority": 5,
  "category": "Estudos",
  "status": "BACKLOG"
}
```

As chaves são as mesmas do modelo Java e do front-end atual. `date` usa o formato do `datetime-local`, sem fuso.

### Erro

```json
{
  "mensagem": "Tarefa inválida",
  "erros": [
    { "campo": "priority", "mensagem": "Prioridade deve ser entre 1 e 5" }
  ]
}
```

`erros` é uma lista vazia quando o problema não é de um campo, como no 404.

## 3. Regras de negócio

**RN-01 — Persistência.** Tarefas e categorias são gravadas pelo GORM em PostgreSQL e continuam lá depois de reiniciar a aplicação. Os testes usam H2 em memória.

**RN-02 — Campos obrigatórios.** `name`, `description`, `date`, `priority` e `category` são obrigatórios ao criar e no `PUT`. Os textos precisam de ao menos um caractere que não seja espaço e são gravados como enviados, sem `trim`.

**RN-03 — Prioridade.** Inteiro de 1 a 5.

**RN-04 — Status.** `BACKLOG`, `TODO`, `DOING` ou `DONE`. É opcional ao criar, com `BACKLOG` como padrão, e obrigatório no `PUT`. Qualquer mudança entre eles é permitida.

**RN-05 — Data de término.** Precisa existir no calendário e não pode ser anterior ao minuto atual. Em `PUT` e `PATCH`, a comparação com o momento atual só é feita se a data mudou: uma tarefa vencida pode ser editada ou concluída.

**RN-06 — Categoria.** Enviada e devolvida como texto. Se não existir, é cadastrada, sem diferenciar maiúsculas. Continua cadastrada mesmo sem tarefas. `GET /categorias` devolve `[{ "id": 1, "nome": "Estudos" }]`, em ordem alfabética.

**RN-07 — Ordenação.** `ordenarPor` aceita `priority`, `date` ou `name`; `direcao` aceita `asc` ou `desc`. O padrão é `priority` em `desc`. Sem `direcao`, `priority` usa `desc` e os outros usam `asc`. Empates são resolvidos pelo `id` crescente.

**RN-08 — Filtros.** `categoria`, `prioridade` e `status`, opcionais e combináveis (todos precisam ser atendidos). A categoria não diferencia maiúsculas. Exemplo: `GET /tarefas?status=TODO&prioridade=5&ordenarPor=date`.

**RN-09 — Códigos de erro.** 400 para requisição que não dá para interpretar: JSON malformado ou parâmetro de consulta inválido. 422 para JSON legível com campo que viola uma regra, com todos os erros de uma vez. 404 para id inexistente. Nenhuma resposta expõe stack trace.

**RN-10 — Campos ignorados.** `id` enviado no corpo e chaves desconhecidas são ignorados.

### Casos de borda

| Caso | Comportamento esperado |
| --- | --- |
| Nenhuma tarefa, ou filtro sem resultado | 200 com `[]` |
| Filtro com categoria não cadastrada | 200 com `[]` |
| `ordenarPor=xyz`, `status=ABC` ou `prioridade=9` na consulta | 400 |
| `date` como `2026-02-30T10:00` ou só `2026-12-29` | 422 no campo `date` |
| `priority` como `"alta"` ou `2.5` | 422 no campo `priority` |
| `PATCH` com corpo `{}` | 200, sem alteração |
| `PATCH` com campo obrigatório `null` | 422 no campo |
| `/tarefas/abc` | 404 |
| Criação recusada por erro em um campo | nenhuma tarefa nem categoria é gravada |
| `DELETE` repetido do mesmo id | 404 na segunda vez |

## 4. Arquitetura

- **Controller:** recebe a requisição, chama o service e escolhe o código HTTP. Sem regra de negócio.
- **Service:** transações, consulta com filtros, cadastro da categoria.
- **Domain (GORM):** `Tarefa` e `Categoria`, com as validações em `constraints`. Uma categoria tem várias tarefas.
- **View:** o corpo JSON das respostas. A interface em Angular é outro projeto.

Versões: Grails 7.2.5, que exige Java 17 ou mais novo, com o Gradle wrapper do projeto gerado. O Grails 8.1.1 existe, mas exige Java 21, e o `JAVA_HOME` deste ambiente é o 17.

## 5. Critérios de aceite

**CA-01 — Criar.** Dado um corpo válido sem `status`, quando `POST /tarefas`, então 201, `Location` com o endereço da tarefa e `status` igual a `BACKLOG`.

**CA-02 — Criar inválida.** Dado um corpo com nome em branco e prioridade 6, quando `POST /tarefas`, então 422 com os dois erros, e nada é gravado.

**CA-03 — Listar no padrão.** Dadas tarefas de prioridade 1, 5 e 3, quando `GET /tarefas`, então 200 na ordem 5, 3, 1.

**CA-04 — Ordenar e filtrar.** Dadas tarefas variadas, quando `GET /tarefas?status=TODO&ordenarPor=date`, então só as `TODO`, da data mais próxima para a mais distante.

**CA-05 — Buscar.** Quando `GET /tarefas/{id}`, então 200 se a tarefa existe e 404 se não existe.

**CA-06 — Editar.** Dada uma tarefa existente, quando `PUT /tarefas/{id}` com corpo válido, então 200 e os novos valores aparecem na busca seguinte.

**CA-07 — Concluir.** Dada uma tarefa vencida, quando `PATCH /tarefas/{id}` com `{"status": "DONE"}`, então 200 e só o status muda.

**CA-08 — Excluir.** Quando `DELETE /tarefas/{id}`, então 204, e a busca seguinte devolve 404.

**CA-09 — Categoria sem repetição.** Dada a categoria `Estudos`, quando uma tarefa é criada com `estudos`, então `GET /categorias` continua com uma só.

**CA-10 — Persistência.** Dada uma tarefa criada com o PostgreSQL, quando a aplicação reinicia, então a tarefa continua na listagem.

**CA-11 — Execução documentada.** Seguindo só o README, em um clone limpo, a API sobe e responde.

CA-01 a CA-09 são verificados por testes automatizados. CA-10 e CA-11, manualmente.

## 6. Impacto no que já existe

| Item atual | Impacto |
| --- | --- |
| CLI Java, front-end JS e os testes de ambos | saem deste repositório; continuam no histórico do git e no repositório `TODOList` (conteúdo conferido: idêntico) |
| Alarmes, Telegram, e-mail e local storage | deixam de existir neste repositório |
| `build.gradle`, `settings.gradle` e Gradle wrapper | substituídos pelos do Grails |
| `src/README.md` | substituído por um `README.md` na raiz, onde o GitHub o exibe |
| `AGENTS.md` | reescrito para o projeto Grails |
| `docs/feature/` e `RELATORIO.md` | mantidos, como registro das features anteriores |
| Categoria com caixa diferente | hoje a tarefa mantém o texto digitado; passa a mostrar o nome já cadastrado (`estudos` vira `Estudos`) |
| Vencimento no passado e texto só com espaços | o CLI aceitava; a API recusa, como o front-end |

## 7. Fora do escopo

Esta feature **não** vai:

- integrar ou criar front-end, incluindo o Angular;
- portar alarmes, Telegram ou e-mail;
- ter usuários, login ou permissões;
- paginar a listagem;
- importar o `tarefas.json` ou dados do local storage;
- alterar o repositório `TODOList`.

## 8. Decisões

Confirmadas pelo autor:

- O Grails fica na raiz e substitui o CLI e o front-end neste repositório.
- PostgreSQL na execução, com docker-compose, e H2 nos testes.
- Escopo: CRUD, status, categoria, filtros e ordenação. Alarmes e Telegram ficam para depois.
- Branch `feature/backendGrails`; o agente faz commit e push por tarefa, no modo direto.

Premissas da escrita, confirmadas pelo autor na aprovação:

- Rotas RESTful (`/tarefas`) no lugar das do exemplo do enunciado (`/tarefas/List`, `/tarefa/Save`).
- Grails 7.2.5 com Java 17.
- A API recusa data no passado, como o front-end, e não aceita como o CLI.
- Sem filtro por período: a "semana atual" do caso de uso é obtida pelo front-end a partir da lista ordenada por data.
- Endpoints documentados no README, sem Swagger, para não adicionar dependência.
- `RELATORIO.md` e as specs antigas permanecem no repositório.
