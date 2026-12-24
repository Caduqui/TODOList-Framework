# Plano: back-end em Spring com API REST

Implementa `docs/feature/backendSpring/spec.md` na branch `feature/backendSpring`. Os códigos `RN-xx` e `CA-xx` são da spec.

Situação: **concluído**, no modo direto. CA-01 a CA-09 e o contrato do CA-11 têm teste automatizado; a tela do CA-11, CA-10, CA-12 e CA-13 foram verificados manualmente.

## Como trabalhar

- Commits pelo `AUTOMACAO-TICKET.md`, modo passo a passo: mostro cada tarefa e, com o "ok", faço commit e push. "Segue direto" dispensa a espera.
- Mensagens no padrão deste repositório (`feat: ...`), sem ID de ticket e sem `Co-Authored-By`. PR e merge só com pedido próprio.
- Teste Spock antes do código: escrevo, vejo falhar, implemento, vejo passar.
- Por tarefa, rodo as specs do que ela altera, em `spring/`. A suíte completa do Spring roda na T7. A do Grails não roda, porque nenhum arquivo dele muda.
- Dúvida ou divergência da spec: paro e pergunto.

## Decisões de implementação

| Tema | Decisão |
| --- | --- |
| Versões | Spring Boot 4.2.1, springdoc 3.3.1, Spock 2.5 (Groovy 5), Gradle 9.9.4 pelo wrapper, Java 17 |
| Linha de base | projeto descartável com essas versões: JPA com H2, corpo como mapa, 415, `/v3/api-docs`, redirecionamento de `/swagger-ui.html` e Spock com `@SpringBootTest` passaram |
| Pacotes | `org.example` com `controller`, `service`, `repository`, `model`, `dto` e `exception` |
| Corpo da requisição | lido como mapa e convertido em `ConversorTarefa`. Só assim o `PATCH` distingue campo ausente de `null`, e todos os erros saem juntos, sem conversão silenciosa de tipos |
| Swagger | como o corpo é um mapa, um DTO descreve o esquema na documentação |
| Hora atual | bean `Clock`, para os testes fixarem a data |
| Banco | `ddl-auto: update` na execução e `create-drop` com H2 nos testes |

## Estrutura ao final

```
spring/
├── build.gradle, settings.gradle, gradlew, gradlew.bat, gradle/
├── docker-compose.yml
├── README.md
└── src/
    ├── main/java/org/example/
    │   ├── TodoListApplication.java
    │   ├── config/        # relógio e dados gerais do OpenAPI
    │   ├── controller/    # TarefaController, CategoriaController, TratadorErros
    │   ├── service/       # TarefaService, CategoriaService, ConversorTarefa, ConsultaTarefas
    │   ├── repository/    # TarefaRepository, CategoriaRepository
    │   ├── model/         # Tarefa, Categoria, StatusTarefa
    │   ├── dto/           # corpos de requisição, resposta e erro
    │   └── exception/
    ├── main/resources/    # application.yml, messages.properties
    └── test/groovy/org/example/
```

## Tarefas

### T1. Base do projeto

- **O que:** projeto Spring Boot em `spring/`, gerado pelo Spring Initializr e revisado, com porta 8081 e H2 nos testes.
- **Validação:** spec que sobe a aplicação; `./gradlew build` em `spring/` passa.
- **Commit:** `feat: adiciona a base do back-end em Spring`

### T2. Modelo e persistência

- **O que:** `Tarefa`, `Categoria`, `StatusTarefa` e repositories, com nome de categoria único sem diferenciar maiúsculas (RN-01, RN-06).
- **Validação:** specs de repository com H2: gravar, buscar, unicidade da categoria.
- **Commit:** `feat: adiciona modelo e repositórios JPA`

### T3. Regras e serviços

- **O que:** conversão e validação do corpo, leitura da consulta, e services com CRUD, filtros, ordenação e transações (RN-02 a RN-08, RN-10).
- **Validação:** specs unitárias de `ConversorTarefa` e `ConsultaTarefas`; specs dos services com H2, incluindo tarefa vencida e criação recusada que não deixa categoria gravada.
- **Commit:** `feat: adiciona serviços de tarefa e categoria`

### T4. Endpoints de consulta

- **O que:** `GET /tarefas`, `GET /tarefas/{id}`, `GET /categorias` e o tratamento central de erros, com 400, 404 e 405 (RN-07 a RN-09).
- **Validação:** specs por HTTP real de CA-03, CA-04 e CA-05.
- **Commit:** `feat: adiciona endpoints de consulta`

### T5. Endpoints de escrita

- **O que:** `POST`, `PUT`, `PATCH` e `DELETE`, com 400, 404, 415 e 422 (RN-02 a RN-06, RN-09, RN-10).
- **Validação:** specs por HTTP real de CA-01, CA-02, CA-06 a CA-09 e dos casos de borda.
- **Commit:** `feat: adiciona endpoints de escrita de tarefas`

### T6. Swagger

- **O que:** descrição dos sete endpoints, parâmetros, corpos e códigos de resposta (RN-11).
- **Validação:** spec que lê `/v3/api-docs` e confere os endpoints; tela aberta no navegador (CA-11).
- **Commit:** `feat: documenta a API com Swagger`

### T7. PostgreSQL, documentação e regressão

- **O que:** `docker-compose.yml` com o banco na 5434 e conexão por variáveis de ambiente; `spring/README.md` com o nome do autor, tecnologias, padrões, execução e endpoints; seção no `README.md` da raiz; `AGENTS.md` com os dois projetos.
- **Validação:** suíte completa do Spring; reinício com o PostgreSQL (CA-10); execução em clone limpo (CA-12); as duas versões no ar juntas (CA-13); repasse de todos os critérios; diff sem arquivo do Grails.
- **Commits:** `feat: grava as tarefas do Spring no PostgreSQL` e `docs: documenta o back-end em Spring`

## O que o "ok" neste plano autoriza

- As dependências novas, só em `spring/`: Spring Boot (web e JPA), springdoc, driver do PostgreSQL, H2 e Spock.
- A pasta `spring/` e as alterações no `README.md` e no `AGENTS.md` da raiz.
- Subir, na T7, o banco do Spring e, para o CA-13, o banco e a API do Grails. Só paro o que eu tiver iniciado.

## Registro de desvios

- T1: sem `.gitignore` próprio em `spring/`, porque o da raiz já cobre `build/` e `.gradle`.
- T6: a documentação do Swagger ficou na interface `TarefaApi`, fora do controller. São três DTOs de requisição, porque os campos obrigatórios mudam entre `POST`, `PUT` e `PATCH`.
- T6: a tela do Swagger foi conferida no navegador durante a T7, quando a API já subia com o PostgreSQL.
- T7: a comparação com o Grails no ar mostrou que ele aceita `/tarefas/`, com barra final, e o Spring não. Corrigido em `RotasConfig`, com teste, em um commit próprio (`fix:`).
