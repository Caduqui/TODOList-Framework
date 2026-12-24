# Plano: back-end em Grails com API REST

Implementa `docs/feature/backendGrails/spec.md` na branch `feature/backendGrails`.

## Como trabalhar
- Commits pelo `AUTOMACAO-TICKET.md`, modo passo a passo: mostro cada tarefa e, com o seu "ok", faço commit e push. "Segue direto" dispensa a espera.
- Mensagens no padrão deste repositório (`feat: ...`), sem ID de ticket e sem `Co-Authored-By`. PR e merge só com pedido próprio.
- Teste Spock antes do código. Por tarefa, rodo as specs afetadas e `./gradlew build`.
- Dúvida ou divergência da spec: paro e pergunto.

## Tarefas
- **T1. Spec e plano.** Marco a spec como aprovada e copio este plano para `docs/feature/backendGrails/plano.md`. Commit: `docs: adiciona spec e plano do back-end em Grails`
- **T2. Base Grails.** Gero o projeto 7.2.5 (perfil REST, Java 17) no scratchpad com o gerador oficial, reviso e trago para a raiz. Commit: `feat: substitui o CLI e o front-end pela base Grails`
  - Apaga: `src/main/java`, `src/main/javascript`, `src/test/groovy`, `src/test/javascript`. O `src/README.md` fica até a T8.
  - Troca: `build.gradle`, `settings.gradle`, Gradle wrapper e `.gitignore`. Preserva: `docs/`, `skills/`, `.idea/`, `RELATORIO.md`.
  - Validação: a aplicação sobe com H2 e o build passa.
- **T3. Domínio.** `Tarefa`, `Categoria` e `StatusTarefa`, com `constraints` e mensagens em português; relógio injetável para a regra da data (RN-02 a RN-05). Commit: `feat: adiciona domínio de tarefa e categoria`
- **T4. Services.** `CategoriaService` (cadastro sem repetir) e `TarefaService` (CRUD transacional, filtros, ordenação), testados com GORM e H2 (RN-06 a RN-08). Commit: `feat: adiciona serviços de tarefa e categoria`
- **T5. Endpoints de leitura.** `GET /tarefas`, `GET /tarefas/{id}`, `GET /categorias`, com JSON e erros 400 e 404 (CA-03 a CA-05). Commit: `feat: adiciona endpoints de consulta`
- **T6. Endpoints de escrita.** `POST`, `PUT`, `PATCH`, `DELETE`, com erros 400, 404 e 422; testes por HTTP real (CA-01, CA-02, CA-06 a CA-09). Commit: `feat: adiciona endpoints de escrita de tarefas`
- **T7. PostgreSQL.** Driver, `docker-compose.yml` e conexão por variáveis de ambiente; H2 só nos testes. Confiro CA-10 reiniciando a aplicação. Commit: `feat: grava as tarefas no PostgreSQL`
- **T8. Documentação e regressão.** `README.md` na raiz com seu nome, tecnologias, padrões, execução e exemplos de `curl`; remove `src/README.md`; reescreve o `AGENTS.md`; repassa todos os critérios e testa em clone limpo (CA-11). Commit: `docs: documenta o back-end em Grails`

## Pontos de atenção
- As portas 5432 e 8080 já estão em uso nesta máquina. O banco do compose sai na 5433, e a porta da API é configurável. Não paro nenhum programa seu.
- Seu ok neste plano autoriza as remoções da T2 e T8 e as dependências do Grails, do H2 e do driver do PostgreSQL, que o `AGENTS.md` manda pedir antes.

## Situação
T1 a T8 concluídas. CA-01 a CA-09 têm teste automatizado; CA-10 (reinício) e CA-11 (clone limpo) foram verificados manualmente com o PostgreSQL.

## Registro de desvios
- T2: `.gitignore` e `settings.gradle` ficaram como estavam, porque já serviam. Página inicial, traduções e wrapper próprio do Grails não foram trazidos.
- T4: a conversão do corpo e a leitura da consulta ficaram em classes próprias (`ConversorTarefa`, `ConsultaTarefas`), fora do binding do Grails, que aplicaria `trim`.
- T8: os ids passaram a ser gerados por tabela; antes, tarefas e categorias dividiam a mesma sequência.
