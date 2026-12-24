# TODO-List: back-end em Spring

API REST para gerenciar tarefas, feita com o Spring Framework. É a mesma API da [versão em Grails](../README.md), na raiz deste repositório, em um projeto independente. O [front-end em Angular](../frontend/README.md) usa esta API por padrão.

**Autor:** Guilherme Lima Conte

## O que a API faz

- Cria, lista, busca, edita, conclui e exclui tarefas.
- Filtra por categoria, prioridade e status, e ordena por prioridade, data ou nome.
- Cadastra categorias automaticamente, sem repetir por diferença de maiúsculas.
- Grava tudo em PostgreSQL.
- Publica a própria documentação pelo Swagger.

## Tecnologias

| Tecnologia | Uso |
| --- | --- |
| Java 17 | linguagem |
| Spring Boot 4.2.1 (Spring MVC, Spring Data JPA) | framework da aplicação |
| Hibernate, pela JPA | persistência |
| PostgreSQL 17 | banco da aplicação, em Docker |
| H2 em memória | banco dos testes |
| springdoc-openapi 3.3.1 | contrato OpenAPI e tela do Swagger |
| Spock 2.5 | testes |
| Gradle 9.9.4 (wrapper) | build |

## Padrões

- **REST:** o recurso fica na URL, a ação no verbo HTTP e o resultado no código de status.
- **MVC em camadas:** o controller recebe a requisição, o service aplica as regras, o repository consulta o banco e o model guarda as entidades.
- **DTO:** as respostas usam objetos próprios, para o contrato não depender das tabelas.
- **Injeção de dependências** pelo construtor.
- **Tratamento de erros centralizado** em `TratadorErros`, com o mesmo formato em todas as respostas.

## Como executar

Requisitos: Java 17, com o `JAVA_HOME` apontando para ele, e Docker. No Windows, use `.\gradlew.bat` no lugar de `./gradlew`.

```bash
cd spring

# 1. subir o banco
docker compose up -d --wait

# 2. subir a API em http://localhost:8081
./gradlew bootRun
```

Se a porta 8081 estiver ocupada, escolha outra: `SERVER_PORT=8091 ./gradlew bootRun`.

Para parar o banco, use `docker compose down`. Os dados são mantidos; `docker compose down -v` também os apaga.

### Configuração

| Variável | Padrão |
| --- | --- |
| `SERVER_PORT` | `8081` |
| `BANCO_URL` | `jdbc:postgresql://localhost:5434/todolist` |
| `BANCO_USUARIO` | `todolist` |
| `BANCO_SENHA` | `todolist` |
| `FRONTEND_URL` | `http://localhost:4200` (origem aceita pelo CORS) |

Os padrões servem só para o ambiente local. As portas são diferentes das da versão Grails (8080 e 5433), então as duas podem rodar juntas, com dados separados.

## Documentação da API

Com a aplicação no ar:

- Swagger, para ler e testar os endpoints: <http://localhost:8081/swagger-ui.html>
- Contrato OpenAPI em JSON: <http://localhost:8081/v3/api-docs>

## Endpoints

| Método e rota | Ação | Sucesso | Erros |
| --- | --- | --- | --- |
| `GET /tarefas` | lista tarefas | 200 | 400 |
| `GET /tarefas/{id}` | busca uma tarefa | 200 | 404 |
| `POST /tarefas` | cria | 201 | 400, 415, 422 |
| `PUT /tarefas/{id}` | substitui todos os campos | 200 | 400, 404, 415, 422 |
| `PATCH /tarefas/{id}` | altera só os campos enviados | 200 | 400, 404, 415, 422 |
| `DELETE /tarefas/{id}` | exclui | 204 | 404 |
| `GET /categorias` | lista categorias | 200 | — |

### Campos da tarefa

| Campo | Regra |
| --- | --- |
| `name`, `description` | texto obrigatório |
| `date` | término, no formato `aaaa-mm-ddThh:mm`, não anterior ao momento atual |
| `priority` | inteiro de 1 a 5 (5 é a mais alta) |
| `category` | texto obrigatório; é cadastrada se não existir |
| `status` | `BACKLOG`, `TODO`, `DOING` ou `DONE`; ao criar é opcional e começa em `BACKLOG` |

Uma tarefa vencida pode ser editada ou concluída sem mudar a data.

### Filtros e ordenação

Parâmetros de `GET /tarefas`, todos opcionais e combináveis:

| Parâmetro | Valores |
| --- | --- |
| `categoria` | nome da categoria, sem diferenciar maiúsculas |
| `prioridade` | 1 a 5 |
| `status` | `BACKLOG`, `TODO`, `DOING`, `DONE` |
| `ordenarPor` | `priority` (padrão), `date`, `name` |
| `direcao` | `asc`, `desc`; o padrão é `desc` para `priority` e `asc` para os outros |

### Exemplos

Use uma data futura ao criar e troque `1` pelo `id` devolvido.

```bash
# criar
curl -i -X POST localhost:8081/tarefas -H 'Content-Type: application/json' -d '{
  "name": "Certificado de curso",
  "description": "Entregar o certificado",
  "date": "2030-12-29T18:00",
  "priority": 5,
  "category": "Estudos"
}'

# listar as BACKLOG, da data mais próxima para a mais distante
curl 'localhost:8081/tarefas?status=BACKLOG&ordenarPor=date'

# concluir
curl -X PATCH localhost:8081/tarefas/1 -H 'Content-Type: application/json' -d '{"status": "DONE"}'

# excluir
curl -i -X DELETE localhost:8081/tarefas/1
```

Resposta de erro:

```json
{
  "mensagem": "Tarefa inválida",
  "erros": [
    { "campo": "priority", "mensagem": "Prioridade deve ser entre 1 e 5" }
  ]
}
```

`400` indica JSON malformado ou parâmetro de consulta inválido; `404`, id ou rota inexistente; `405`, verbo não aceito na rota; `415`, corpo que não é `application/json`; `422`, campo que não atende a uma regra.

## Testes

```bash
./gradlew build
```

Compila e roda todos os testes. Não precisa do Docker: eles usam H2 em memória. Uma spec só: `./gradlew test --tests '*EscritaApiSpec'`.

## Estrutura

```
src/main/java/org/example/
├── config/        relógio, rotas e dados do OpenAPI
├── controller/    endpoints, documentação deles e tratamento de erros
├── service/       regras, transações e conversão do que chega
├── repository/    consultas com Spring Data JPA
├── model/         Tarefa, Categoria e StatusTarefa
├── dto/           corpos de requisição e resposta
└── exception/
src/main/resources/    configuração e textos de erro
src/test/groovy/       testes unitários, de banco e por HTTP
```

A especificação e o plano estão em `docs/feature/backendSpring/`, na raiz do repositório.
