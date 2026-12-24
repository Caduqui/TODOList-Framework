# AGENTS.md

Guia para agentes de código que trabalham neste repositório. Leia antes de alterar qualquer arquivo.

## Visão geral

Gerenciador de tarefas com uma API REST, em duas versões independentes com o mesmo contrato, e um front-end:

- **Grails**, na raiz, com persistência em PostgreSQL pelo GORM.
- **Spring**, em `spring/`, com JPA/Hibernate e Swagger. Veja a seção "Versão Spring".
- **Front-end** em Angular, em `frontend/`, que funciona com qualquer uma das duas. Veja a seção "Front-end".

As seções "Stack e estrutura", "Como executar e testar" e "Convenções" descrevem a versão Grails, salvo quando citam o Spring ou o front-end. O CLI em Java e o front-end em JavaScript que o antecederam estão no repositório `TODOList` e no histórico do git.

Funcionalidades: CRUD de tarefas, alteração parcial (usada para concluir), filtros por categoria, prioridade e status, ordenação e listagem de categorias. Alarmes, Telegram, e-mail e usuários não existem aqui.

O contrato completo está em `docs/feature/backendGrails/spec.md` e `docs/feature/backendSpring/spec.md`; o do front-end, em `docs/feature/frontendAngular/spec.md`; e os exemplos de uso, no `README.md` de cada versão. As outras pastas de `docs/feature/` e o `RELATORIO.md` descrevem a versão anterior: não valem como regra para este código.

### Regras de domínio

Valem para as duas versões. Uma mudança de regra ou de contrato precisa ser feita nas duas, ou a diferença precisa estar na spec. Os arquivos citados são os do Grails.

- Prioridade: inteiro de 1 a 5. A faixa está em `Tarefa` (`PRIORIDADE_MINIMA`, `PRIORIDADE_MAXIMA`), no filtro de `ConsultaTarefas` e nos textos de `messages.properties`; mude os três juntos.
- Status: `BACKLOG`, `TODO`, `DOING`, `DONE` (enum `StatusTarefa`, citado também nos textos de `messages.properties`). Começa em `BACKLOG`; é opcional no `POST` e obrigatório no `PUT`.
- Data de término: não pode ser anterior ao minuto atual, mas a comparação só é feita se a data mudou. Uma tarefa vencida pode ser editada ou concluída.
- Textos: ao menos um caractere que não seja espaço, gravados sem `trim`.
- Categoria: entra e sai da API como texto. É cadastrada se não existir, comparada por `chave` (nome em minúsculas), e continua cadastrada sem tarefas. A resposta traz o nome já cadastrado.
- Ordenação padrão: prioridade decrescente, com empate pelo `id` crescente.
- Erros: 400 para JSON malformado ou parâmetro de consulta inválido, 422 para campo que viola uma regra (todos de uma vez), 404 para id inexistente. Corpo sempre `{ "mensagem", "erros": [{ "campo", "mensagem" }] }`.

## Stack e estrutura

- Grails 7.2.5 (Spring Boot 3.5, Groovy 4, GORM com Hibernate 5), Java 17 ou mais novo, Gradle 8.14 pelo wrapper.
- PostgreSQL 17 na execução, pelo `docker-compose.yml`; H2 em memória no ambiente `test`.
- Testes com Spock.

```
grails-app/
├── conf/application.yml           # banco por variáveis de ambiente; H2 no ambiente test
├── conf/spring/resources.groovy   # bean `relogio`
├── controllers/org/example/       # UrlMappings, TarefaController, CategoriaController
├── domain/org/example/            # Tarefa, Categoria, com as validações em `constraints`
├── i18n/messages.properties       # textos de erro, só em português
├── init/org/example/              # Application (ponto de entrada) e BootStrap
├── services/org/example/          # TarefaService, CategoriaService
└── views/                         # JSON das respostas (.gson)
src/main/groovy/org/example/       # ConversorTarefa, ConsultaTarefas, StatusTarefa e exceções
src/test/groovy/org/example/       # testes unitários
src/integration-test/groovy/org/example/  # testes com banco e por HTTP
```

## Como executar e testar

```bash
docker compose up -d --wait              # banco, na porta 5433
./gradlew bootRun                        # API na 8080
SERVER_PORT=8090 ./gradlew bootRun       # em outra porta

./gradlew build                          # compila e roda todos os testes; não usa o Docker
./gradlew integrationTest --tests '*EscritaApiSpec'   # uma spec
```

O Gradle usa o JDK do `JAVA_HOME`, não o `java` do `PATH`.

### Pontos de atenção conhecidos

- As tabelas são criadas e ajustadas pelo Hibernate (`dbCreate: update`), que não remove nem renomeia colunas. Não há migrations.
- Requisições simultâneas que cadastram a mesma categoria nova: a restrição de unicidade impede a repetição, mas só a primeira é atendida e as outras recebem 500 (verificado). Repetir a requisição funciona.
- A ordenação por nome segue a collation do banco: PostgreSQL e H2 podem ordenar maiúsculas e acentos de forma diferente.
- `GET /tarefas` não tem paginação.
- A API não tem autenticação.
- Um texto com o caractere nulo (`\u0000`) recebe 500, porque o PostgreSQL não o aceita (verificado nas duas versões).

Esses pontos são registro de contexto, não tarefas. Não os corrija fora do escopo pedido.

## Versão Spring

Java 17, Spring Boot 4.2.1, springdoc 3.3.1, Gradle 9.9.4 e testes em Spock 2.5. Tem build, wrapper e `docker-compose.yml` próprios: rode tudo de dentro de `spring/`.

```bash
cd spring
docker compose up -d --wait              # banco, na porta 5434
./gradlew bootRun                        # API na 8081, Swagger em /swagger-ui.html
./gradlew build                          # compila e roda todos os testes, com H2; não usa o Docker
./gradlew test --tests '*EscritaApiSpec' # uma spec
```

- **Pacotes** em `org.example`: `controller`, `service`, `repository`, `model`, `dto`, `exception` e `config`. O controller não acessa repository; a resposta é um DTO, nunca a entidade.
- **Corpo da requisição:** chega como `Map` e passa por `ConversorTarefa`. Não troque por um DTO tipado: o Jackson converteria tipos em silêncio, e o `PATCH` não distinguiria campo ausente de `null`. `TarefaCriacao`, `TarefaSubstituicao` e `TarefaAlteracao` só descrevem o corpo no Swagger.
- **Endpoint novo ou alterado:** a documentação fica em `TarefaApi`, e `DocumentacaoApiSpec` confere rotas e códigos.
- **Erros:** o service lança uma exceção de `exception`, e `TratadorErros` escolhe o código HTTP. Os textos ficam em `messages.properties`, na chave `tarefa.<campo>.<codigo>`.
- **Faixa de prioridade:** em `Tarefa`, no filtro de `ConsultaTarefas`, em `TarefaApi`, nos DTOs do Swagger e em `messages.properties`.
- **Testes:** os que usam banco e aplicação estendem `IntegracaoSpec`, que para o relógio em `AGORA` e limpa o banco; os que chamam a API estendem `ApiSpec`.
- **Diferenças em relação ao Grails:** 415 para corpo que não é `application/json` e 405 para verbo não aceito na rota.

## Front-end

Angular 22 (standalone, signals), TypeScript 6, Vitest e CSS puro. Rode tudo de dentro de `frontend/`.

```bash
cd frontend
npm ci
npm start                    # http://localhost:4200, com a API Spring na 8081
npm test -- --watch=false
npm run build
npx prettier --check src
```

- **Endereço da API:** só em `src/environments/environment.ts`.
- **Pastas** em `src/app`: `pages` (uma por rota), `components` (apresentação, sem conhecer a API), `services`, `models` e `utils`. Só `TarefaService` e `CategoriaService` usam o `HttpClient`.
- **Lista de tarefas:** o estado, a recarga e as ações de concluir e excluir ficam em `ListagemTarefas`, que cada página fornece em `providers`.
- **Filtros e ordenação:** a URL guarda as escolhas, e a API as aplica. Só o corte da semana é feito no front-end.
- **Datas:** texto no formato da API, comparado como texto; não converta para UTC.
- **Hora atual:** pelo token `AGORA`, nunca `new Date()` direto.
- **Erros:** passam por `lerErro`. Validadores e erros 422 usam a chave `mensagem` do `FormControl`.
- **Regras de domínio:** `utils/validadores.ts` e `models/tarefa.ts` repetem as da API; mude junto.
- **Testes:** ao lado do arquivo (`*.spec.ts`). Os de tela usam `abrir()`, de `src/testes/apoio.ts`, com a API simulada e o relógio parado.

## Convenções

- Código, mensagens e commits em português. Indentação de 4 espaços (2 em YAML).
- Pacote único `org.example`. Uma classe por arquivo, com o Javadoc `@author Guilherme Lima Conte`.
- As chaves do JSON e os atributos de `Tarefa` são em inglês (`name`, `date`, `priority`...); o resto do código é em português. Não renomeie.
- Comentários só para o porquê que o código não mostra.
- Controller: lê a requisição, chama o service e escolhe o código HTTP. Não acessa o GORM nem contém regra de negócio.
- Service: transações (`@Transactional`, `@ReadOnly`) e consultas. Para recusar, lança uma das exceções de `src/main/groovy`; é a exceção que desfaz a transação.
- Domínio: regra de um campo fica em `constraints` e devolve um código, com o texto em `messages.properties` na chave `tarefa.<campo>.<codigo>`.
- Rotas são explícitas em `UrlMappings`, com substantivo no plural.
- Não use o binding do Grails (`new Tarefa(mapa)`, `bindData`, command objects) para dados da API: ele aplica `trim` e converte tipos em silêncio. O corpo passa por `ConversorTarefa`.
- O perfil REST não tem taglibs: `message` e `createLink` não existem nos controllers. Use `messageSource` e `grailsLinkGenerator`.
- O que depende da hora usa o bean `relogio` (`java.time.Clock`).
- CORS: só a origem de `FRONTEND_URL` é aceita (padrão `http://localhost:4200`). No `application.yml`, `allowedOrigins` precisa ser um valor simples: em uma lista a variável não é resolvida.

### Testes

- Teste antes do código, em Spock: nome em português que descreve o comportamento, e blocos `given:`, `when:`, `then:`, `expect:` com descrição.
- Classe isolada: spec unitária em `src/test`. Service e endpoint: em `src/integration-test`; as que chamam a API estendem `ApiSpec` e também levam `@Integration`.
- Os testes de integração gravam de verdade no H2; limpe com `LimpezaBanco.limpar()` no `cleanup`.

### Commits

Curtos, um por tarefa, com prefixo `feat:`, `fix:`, `refactor:` ou `docs:`. Branches `feature/<nome>`; a principal é `main`.

## Restrições

Não faça nada disto sem pedir antes:

- Alterar o contrato da API ou as regras de domínio além do que a spec da feature prevê.
- Alterar funcionalidades, refatorar ou renomear fora do escopo pedido.
- Mudar tabelas ou colunas existentes.
- Adicionar dependências, plugins ou ferramentas.
- Mudar a estrutura de pastas, o pacote, o Gradle wrapper, o `.gitignore` ou `.idea/`.
- Colocar senha ou credencial real no repositório.
- Fazer commit, push, criar ou trocar de branch, ou reescrever histórico.

Sempre:

- Mantenha a mudança mínima e restrita à feature.
- Rode `./gradlew build` depois de alterar código, na raiz para o Grails ou em `spring/` para o Spring; no front-end, os testes, o build e a formatação. Informe o resultado.
- Se encontrar um problema fora do escopo, relate em vez de corrigir.
- Em caso de dúvida sobre o escopo, pergunte.
