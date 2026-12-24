# Spec: back-end em Spring com API REST

Branch: `feature/backendSpring` · Escopo: a pasta nova `spring/`, um projeto independente ao lado da versão Grails, que continua na raiz.

Situação: **implementada**. Plano em `docs/feature/backendSpring/plano.md`.

## 1. Contexto e objetivo

O desafio pede o back-end do TODO-List com Spring Framework, API RESTful e persistência por JPA/Hibernate. A mesma API já existe em Grails, na raiz deste repositório. A versão Spring convive com ela: mantém o contrato e as regras, troca o framework e acrescenta a documentação interativa pelo Swagger.

Caso de uso de referência: Sandubinha abre a página inicial e o front-end busca as tarefas na API, em diferentes ordenações. Depois ele cria, conclui e exclui tarefas, e cada ação vira uma requisição. O front-end não faz parte da entrega: a API é exercida por testes, pelo Swagger e por `curl`.

### O que é comunicação cliente/servidor

| Funcionalidade do TODO-List | Requisição ao servidor | Nesta entrega |
| --- | --- | --- |
| Listar, filtrar e ordenar tarefas | sim | sim |
| Criar, editar e remover tarefa | sim | sim |
| Mudar o status (concluir) | sim | sim |
| Listar categorias | sim | sim |
| Status de várias tarefas de uma vez | sim, uma requisição por tarefa | pelo `PATCH` |
| Adicionar, listar e excluir alarmes | sim | não |
| Avisos no Telegram | não, é tarefa interna do servidor | não |
| Validação de formulário, seleção de cards, modais | não, ocorre no navegador | não |

## 2. Contrato da API

JSON em UTF-8, nas requisições e nas respostas com corpo.

| Método e rota | Ação | Sucesso | Erros |
| --- | --- | --- | --- |
| `GET /tarefas` | lista, com filtros e ordenação | 200 | 400 |
| `GET /tarefas/{id}` | busca uma tarefa | 200 | 404 |
| `POST /tarefas` | cria | 201, com a tarefa e o cabeçalho `Location` | 400, 415, 422 |
| `PUT /tarefas/{id}` | substitui todos os campos editáveis | 200, com a tarefa | 400, 404, 415, 422 |
| `PATCH /tarefas/{id}` | altera só os campos enviados | 200, com a tarefa | 400, 404, 415, 422 |
| `DELETE /tarefas/{id}` | exclui | 204, sem corpo | 404 |
| `GET /categorias` | lista as categorias cadastradas | 200 | — |

O enunciado cita `GET /tarefas/` e `POST /tarefa/xx`. A API usa `/tarefas` nos dois: em REST o recurso tem um nome só e o verbo indica a ação.

### Tarefa

```json
{
  "id": 1,
  "name": "Certificado de curso",
  "description": "Entregar o certificado",
  "date": "2030-12-29T18:00",
  "priority": 5,
  "category": "Estudos",
  "status": "BACKLOG"
}
```

`date` usa o formato do `datetime-local`, sem segundos nem fuso.

### Erro

```json
{
  "mensagem": "Tarefa inválida",
  "erros": [
    { "campo": "priority", "mensagem": "Prioridade deve ser entre 1 e 5" }
  ]
}
```

`erros` é uma lista vazia quando o problema não é de um campo, como no 404. Os textos são os mesmos da versão Grails.

## 3. Regras de negócio

**RN-01 — Persistência.** Tarefas e categorias são gravadas por JPA/Hibernate em PostgreSQL e continuam lá depois de reiniciar a aplicação. Os testes usam H2 em memória.

**RN-02 — Campos obrigatórios.** `name`, `description`, `date`, `priority` e `category` são obrigatórios no `POST` e no `PUT`. Os textos precisam de ao menos um caractere que não seja espaço e são gravados como enviados, sem `trim`.

**RN-03 — Prioridade.** Inteiro de 1 a 5.

**RN-04 — Status.** `BACKLOG`, `TODO`, `DOING` ou `DONE`. Opcional no `POST`, com `BACKLOG` como padrão, e obrigatório no `PUT`. Qualquer mudança entre eles é permitida.

**RN-05 — Data de término.** Precisa existir no calendário e não pode ser anterior ao minuto atual. Em `PUT` e `PATCH`, a comparação com o momento atual só é feita se a data mudou: uma tarefa vencida pode ser editada ou concluída.

**RN-06 — Categoria.** Enviada e devolvida como texto. Se não existir, é cadastrada, sem diferenciar maiúsculas; a resposta traz o nome já cadastrado. Continua cadastrada mesmo sem tarefas. `GET /categorias` devolve `[{ "id": 1, "nome": "Estudos" }]`, em ordem alfabética.

**RN-07 — Ordenação.** `ordenarPor` aceita `priority` (padrão), `date` ou `name`; `direcao` aceita `asc` ou `desc`. Sem `direcao`, `priority` usa `desc` e os outros usam `asc`. Empates são resolvidos pelo `id` crescente.

**RN-08 — Filtros.** `categoria`, `prioridade` e `status`, opcionais e combináveis (todos precisam ser atendidos). A categoria não diferencia maiúsculas.

**RN-09 — Códigos de erro.** 400 para requisição que não dá para interpretar: JSON malformado, corpo que não é um objeto ou parâmetro de consulta inválido. 422 para JSON legível com campo que viola uma regra, com todos os erros de uma vez. 404 para id ou rota inexistente, 405 para verbo não aceito na rota e 415 para corpo que não é `application/json`. Todos usam o corpo de erro da seção 2, e nenhum expõe stack trace.

**RN-10 — Campos ignorados.** `id` no corpo e chaves desconhecidas são ignorados.

**RN-11 — Documentação.** A API publica o contrato OpenAPI em `/v3/api-docs` e a tela do Swagger em `/swagger-ui.html`, com descrição, parâmetros, corpo e códigos de resposta de cada endpoint.

### Casos de borda

| Caso | Comportamento esperado |
| --- | --- |
| Nenhuma tarefa, ou filtro sem resultado | 200 com `[]` |
| Filtro com categoria não cadastrada | 200 com `[]` |
| `ordenarPor=xyz`, `status=ABC` ou `prioridade=9` na consulta | 400 |
| Parâmetro de consulta repetido na URL | 400 |
| `date` como `2030-02-30T10:00` ou só `2030-12-29` | 422 no campo `date` |
| `priority` como `"5"`, `"alta"` ou `2.5` | 422 no campo `priority` |
| `name` como número | 422 no campo `name` |
| `PATCH` com corpo `{}` | 200, sem alteração |
| `PATCH` com campo obrigatório `null` | 422 no campo |
| `/tarefas/abc` | 404 |
| Criação recusada por erro em um campo | nenhuma tarefa nem categoria é gravada |
| `DELETE` repetido do mesmo id | 404 na segunda vez |

## 4. Arquitetura

- **Controller:** recebe a requisição, chama o service e escolhe o código HTTP. Sem regra de negócio nem acesso ao banco.
- **Service:** regras, transações e cadastro da categoria.
- **Repository:** consultas com Spring Data JPA.
- **Model:** entidades JPA `Tarefa` e `Categoria`. Uma categoria tem várias tarefas.
- **Tratamento de erros:** centralizado, em um `@RestControllerAdvice`.

A resposta usa objetos próprios (DTOs), e não as entidades, para que o contrato não dependa das tabelas.

Produção em Java 17, o JDK do `JAVA_HOME` deste ambiente, com Spring Boot. Testes em Spock. As versões exatas são definidas no plano, depois de verificadas juntas.

### Convivência com o Grails

- `spring/` tem o próprio build, Gradle wrapper e `docker-compose.yml`. Nenhum dos dois projetos depende do outro.
- Por padrão, a API Spring usa a porta 8081 e um PostgreSQL próprio na 5434. O Grails continua na 8080 e na 5433, então os dois podem rodar ao mesmo tempo, com dados separados.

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

**CA-11 — Swagger.** Com a API no ar, `/v3/api-docs` lista os sete endpoints e `/swagger-ui.html` abre no navegador.

**CA-12 — Execução documentada.** Seguindo só o README, em um clone limpo, a API sobe e responde.

**CA-13 — Convivência.** Com o Grails no ar, a versão Spring sobe sem conflito de porta, e uma tarefa criada em uma não aparece na outra.

CA-01 a CA-09 e a parte de `/v3/api-docs` do CA-11 são verificados por testes automatizados. O restante, manualmente.

## 6. Impacto no que já existe

| Item atual | Impacto |
| --- | --- |
| Código, testes, build e `docker-compose.yml` do Grails | sem impacto: nenhum arquivo alterado |
| `README.md` da raiz | ganha uma seção que aponta para `spring/README.md` |
| `AGENTS.md` da raiz | passa a descrever os dois projetos e os comandos de cada um |
| Contrato da API | o mesmo do Grails, exceto o 415: lá, o corpo é lido sem conferir o `Content-Type` |

## 7. Fora do escopo

Esta feature **não** vai:

- alterar, mover ou remover a versão Grails;
- criar ou integrar front-end, nem configurar CORS;
- portar alarmes, Telegram ou e-mail;
- ter usuários, login ou permissões;
- paginar a listagem ou filtrar por período;
- importar dados das versões anteriores;
- usar migrations: as tabelas são criadas pelo Hibernate, como no Grails;
- tratar duas requisições simultâneas que cadastram a mesma categoria nova: a unicidade no banco impede a repetição, mas uma delas pode receber 500, como no Grails.

## 8. Decisões

Confirmadas pelo autor:

- O Spring fica na pasta `spring/` deste repositório, em paralelo ao Grails, e não em um repositório novo.
- Produção em Java e testes em Spock.
- Swagger pelo springdoc, como dependência nova.
- Sem filtro por período: o front-end obtém a semana atual da lista ordenada por data.
- Mesmo contrato, regras e escopo da versão Grails, incluindo a recusa de data no passado.
- Commit e push por tarefa, feitos pelo agente depois da aprovação, sem assinatura de IA.
- Corpo que não é `application/json` recebe 415.
- CORS fica para a integração do front-end, quando o endereço dele for conhecido.
- Banco e portas separados dos do Grails (API na 8081, PostgreSQL na 5434).
