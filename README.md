# TODO-List: back-end em Grails

API REST para gerenciar tarefas, feita com o Grails Framework. É a versão com framework do back-end do [TODOList](https://github.com/Caduqui/TODOList), que era um programa de terminal em Java puro.

**Autor:** Guilherme Lima Conte

> A mesma API também existe em **Spring**, em um projeto independente na pasta [`spring/`](spring/README.md). Este arquivo descreve a versão em Grails.
>
> A interface web, em **Angular**, fica na pasta [`frontend/`](frontend/README.md) e funciona com qualquer uma das duas APIs.

## O que a API faz

- Cria, lista, busca, edita, conclui e exclui tarefas.
- Filtra por categoria, prioridade e status, e ordena por prioridade, data ou nome.
- Cadastra categorias automaticamente, sem repetir por diferença de maiúsculas.
- Grava tudo em PostgreSQL.

O front-end tem o próprio guia, com tecnologias, padrões e execução: [`frontend/README.md`](frontend/README.md).

## Tecnologias

| Tecnologia | Uso |
| --- | --- |
| Grails 7.2.5 (Spring Boot 3.5, Groovy 4) | framework da aplicação |
| GORM com Hibernate 5 | persistência |
| PostgreSQL 17 | banco da aplicação, em Docker |
| H2 em memória | banco dos testes |
| JSON Views | corpo das respostas |
| Spock | testes |
| Gradle 8.14 (wrapper) | build |

## Padrões

- **REST:** o recurso fica na URL, a ação no verbo HTTP e o resultado no código de status.
- **MVC:** os controllers recebem as requisições, o domínio guarda os dados e as validações, e as views montam o JSON.
- **Camada de serviço:** transações e consultas ficam nos services, fora dos controllers.
- **Injeção de dependências:** services e relógio são fornecidos pelo Spring.

## Como executar

Requisitos: Java 17 ou mais novo, com o `JAVA_HOME` apontando para ele, e Docker. No Windows, use `.\gradlew.bat` no lugar de `./gradlew`.

```bash
# 1. subir o banco
docker compose up -d --wait

# 2. subir a API em http://localhost:8080
./gradlew bootRun
```

Se a porta 8080 estiver ocupada, escolha outra: `SERVER_PORT=8090 ./gradlew bootRun`.

Para parar o banco, use `docker compose down`. Os dados são mantidos; `docker compose down -v` também os apaga.

### Configuração

| Variável | Padrão |
| --- | --- |
| `SERVER_PORT` | `8080` |
| `BANCO_URL` | `jdbc:postgresql://localhost:5433/todolist` |
| `BANCO_USUARIO` | `todolist` |
| `BANCO_SENHA` | `todolist` |
| `FRONTEND_URL` | `http://localhost:4200` (origem aceita pelo CORS) |

Os padrões servem só para o ambiente local. O banco usa a porta 5433 para não disputar a 5432 com um PostgreSQL já instalado.

## Endpoints

| Método e rota | Ação | Sucesso | Erros |
| --- | --- | --- | --- |
| `GET /tarefas` | lista tarefas | 200 | 400 |
| `GET /tarefas/{id}` | busca uma tarefa | 200 | 404 |
| `POST /tarefas` | cria | 201 | 400, 422 |
| `PUT /tarefas/{id}` | substitui todos os campos | 200 | 400, 404, 422 |
| `PATCH /tarefas/{id}` | altera só os campos enviados | 200 | 400, 404, 422 |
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
curl -i -X POST localhost:8080/tarefas -H 'Content-Type: application/json' -d '{
  "name": "Certificado de curso",
  "description": "Entregar o certificado",
  "date": "2030-12-29T18:00",
  "priority": 5,
  "category": "Estudos"
}'

# listar as TODO, da data mais próxima para a mais distante
curl 'localhost:8080/tarefas?status=TODO&ordenarPor=date'

# concluir
curl -X PATCH localhost:8080/tarefas/1 -H 'Content-Type: application/json' -d '{"status": "DONE"}'

# excluir
curl -i -X DELETE localhost:8080/tarefas/1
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

`400` indica JSON malformado ou parâmetro de consulta inválido; `422`, campo que não atende a uma regra; `404`, id inexistente.

## Testes

```bash
./gradlew build
```

Compila e roda todos os testes. Não precisa do Docker: eles usam H2 em memória. `./gradlew test` roda só os unitários e `./gradlew integrationTest`, só os que sobem a aplicação e a chamam por HTTP.

## Estrutura

```
grails-app/
├── conf/          configuração da aplicação e do banco
├── controllers/   rotas e controllers
├── domain/        Tarefa e Categoria
├── i18n/          mensagens de erro
├── services/      operações e transações
└── views/         JSON das respostas
src/main/groovy/   conversão do corpo, consulta e exceções
src/test/          testes unitários
src/integration-test/  testes com a aplicação no ar
```

A especificação e o plano desta versão estão em `docs/feature/backendGrails/`. As outras pastas de `docs/feature/` e o `RELATORIO.md` documentam a versão anterior, em Java e JavaScript.
