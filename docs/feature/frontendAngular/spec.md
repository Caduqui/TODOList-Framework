# Spec: front-end em Angular integrado à API

Branch: `feature/frontendAngular` · Escopo: a pasta nova `frontend/` e a configuração de CORS das versões Grails (raiz) e Spring (`spring/`).

Situação: **implementada**. Plano em `docs/feature/frontendAngular/plano.md`.

## 1. Contexto e objetivo

O desafio pede o front-end do TODO-List em Angular, com binding de dados, diretivas estruturais, rotas e integração com o back-end. O repositório já tem a API em duas versões com o mesmo contrato, mas nenhuma tela: a anterior, em JavaScript puro, está no repositório `TODOList` e grava no `localStorage`.

Caso de uso de referência: Sandubinha abre a página inicial e vê as tarefas da semana atual. Dali ele cria, conclui e exclui tarefas. Cada ação vira uma requisição, e a tela mostra uma mensagem com o resultado.

## 2. Telas e rotas

| Rota | Tela | Requisições |
| --- | --- | --- |
| `/` | página inicial, com as tarefas da semana atual | `GET /tarefas?ordenarPor=date` |
| `/tarefas` | lista completa, com filtros e ordenação | `GET /tarefas`, `GET /categorias` |
| `/tarefas/nova` | formulário de criação | `GET /categorias`, `POST /tarefas` |
| `/tarefas/:id/editar` | formulário de edição | `GET /tarefas/{id}`, `GET /categorias`, `PUT /tarefas/{id}` |
| qualquer outra | "Página não encontrada", com link para o início | — |

Concluir (`PATCH`) e excluir (`DELETE`) são ações de cada tarefa, na página inicial e na lista. A barra lateral aparece em todas as telas, com links para Início, Tarefas e Nova tarefa, e destaca a rota atual.

## 3. Regras de negócio

**RN-01 — Semana atual.** A página inicial mostra as tarefas com término de segunda-feira 00:00 a domingo 23:59 da semana corrente, no horário do navegador, da data mais próxima para a mais distante, incluindo as concluídas. A API não filtra por período, então o corte é feito no front-end.

**RN-02 — Lista.** Mostra nome, descrição, data, prioridade, categoria e status. A ordem padrão é a da API: prioridade decrescente.

**RN-03 — Ordenação e filtros.** Ordena por prioridade, data ou nome, nas duas direções, e filtra por categoria, prioridade e status, de forma combinável. A API faz as duas coisas; o front-end só envia os parâmetros. As escolhas ficam na URL, então sobrevivem a recarregar a página e ao botão Voltar.

**RN-04 — Criar.** O formulário tem nome, descrição, data de término, prioridade, categoria e status, que começa em `BACKLOG`. A categoria é texto livre com sugestão das já cadastradas. Ao salvar, mostra "Tarefa inserida" e vai para a lista.

**RN-05 — Editar.** Mesmo formulário, preenchido com a tarefa. Ao salvar, mostra "Tarefa atualizada" e vai para a lista.

**RN-06 — Validação em tempo real.** Cada campo é um `FormControl`, validado a cada mudança, com o erro exibido depois que a pessoa mexe no campo ou tenta salvar. As regras são as da API: textos com ao menos um caractere que não seja espaço, prioridade inteira de 1 a 5 e data não anterior ao minuto atual. Na edição, a data só é comparada com o momento atual se tiver mudado. Os textos são enviados sem `trim`.

**RN-07 — Concluir.** Muda só o status para `DONE` e mostra "Tarefa concluída". A ação não aparece em tarefas já concluídas; para reabrir, edita-se o status.

**RN-08 — Excluir.** Pede confirmação com o nome da tarefa. Depois de excluir, mostra "Tarefa excluída" e a tarefa sai da tela.

**RN-09 — Mensagens.** O resultado de cada ação aparece em uma área única, anunciada por leitores de tela. O carregamento de uma lista mostra "Tarefas carregadas".

**RN-10 — Erros da API.**

| Resposta | Comportamento |
| --- | --- |
| 422 | cada erro aparece no campo correspondente, e o formulário mantém o que foi digitado |
| 404 | mensagem "Tarefa não encontrada" e volta para a lista atualizada |
| 400, 500 e outros | a `mensagem` da API, ou um texto genérico se não houver |
| sem conexão | "Não foi possível conectar à API", com opção de tentar de novo na carga da tela |

**RN-11 — Requisição em andamento.** A tela indica o carregamento, e o botão da ação fica desabilitado até a resposta, para não enviar duas vezes.

**RN-12 — Endereço da API.** Fica em um único arquivo de configuração. O padrão é a versão Spring, `http://localhost:8081`; trocar para `http://localhost:8080` usa a Grails, sem mudar código.

**RN-13 — CORS.** As duas APIs aceitam, nas rotas `/tarefas` e `/categorias`, chamadas da origem do front-end com `GET`, `POST`, `PUT`, `PATCH` e `DELETE`. A origem padrão é `http://localhost:4200`, alterável pela variável de ambiente `FRONTEND_URL`. Outras origens são recusadas.

### Casos de borda

| Caso | Comportamento esperado |
| --- | --- |
| Nenhuma tarefa na semana | "Nenhuma tarefa para esta semana", com link para criar |
| Filtro sem resultado | "Nenhuma tarefa encontrada", com opção de limpar os filtros |
| Tarefa vencida e não concluída | indicação "Vencida", em texto; pode ser editada e concluída |
| Concluir uma tarefa com filtro de status ativo | a lista é recarregada, e a tarefa some se não atender mais ao filtro |
| Parâmetro inválido digitado na URL | mostra o erro 400 da API, com opção de limpar os filtros |
| `/tarefas/999/editar` com id inexistente | tratado como o 404 da RN-10 |
| Tela de celular | sem rolagem horizontal; a barra lateral vira um menu no topo |

## 4. Arquitetura

- **Página:** componente ligado a uma rota. Busca os dados pelo service e trata o resultado.
- **Componente de apresentação:** recebe dados por `input` e avisa por `output`, sem conhecer a API. São a barra lateral, a lista de tarefas, os filtros e a área de mensagens.
- **Service:** `TarefaService` e `CategoriaService` são os únicos que usam o `HttpClient`, e devolvem `Observable`.
- **Model:** interfaces com os mesmos nomes de campo do JSON.

Angular 22 com TypeScript, componentes standalone, Reactive Forms e CSS puro, sem biblioteca de componentes. Os testes usam o executor padrão do Angular CLI. As versões exatas são definidas no plano, depois de verificadas juntas.

Como os requisitos obrigatórios são atendidos:

| Requisito | Onde |
| --- | --- |
| Binding de dados | interpolação, propriedades e eventos nos componentes; `FormControl` no formulário |
| Diretiva estrutural | `@if` e `@for`, a sintaxe atual, e ao menos um `*ngTemplateOutlet`, uma diretiva estrutural no sentido estrito |
| Rotas | seção 2 |
| Integração com o back-end | services e RN-13 |

## 5. Critérios de aceite

**CA-01 — Semana.** Dadas tarefas para hoje e para daqui a 30 dias, quando a página inicial abre, então só a de hoje aparece, com "Tarefas carregadas".

**CA-02 — Limites da semana.** Dadas tarefas no domingo às 23:59 e na segunda seguinte às 00:00, então só a primeira aparece.

**CA-03 — Ordenar e filtrar.** Quando a pessoa filtra por `TODO` e ordena por data, então a requisição leva `status=TODO&ordenarPor=date`, a URL guarda as escolhas e recarregar a página as mantém.

**CA-04 — Criar.** Dado o formulário válido, quando a pessoa salva, então a tarefa é gravada, aparece "Tarefa inserida" e a lista a exibe.

**CA-05 — Validar.** Dado nome só com espaços e prioridade 6, então os dois erros aparecem nos campos e nenhuma requisição é enviada.

**CA-06 — Erro 422.** Dado um 422 no campo `date`, então a mensagem da API aparece na data e os valores digitados continuam.

**CA-07 — Editar vencida.** Dada uma tarefa vencida, quando só o nome muda, então a edição é aceita.

**CA-08 — Concluir.** Quando a pessoa conclui uma tarefa, então o corpo do `PATCH` é `{"status":"DONE"}` e a tela mostra o novo status.

**CA-09 — Excluir.** Quando a pessoa cancela a confirmação, nada é enviado; quando confirma, a tarefa sai da tela.

**CA-10 — API fora do ar.** Dada a API parada, então aparece a mensagem de conexão, e tentar de novo funciona depois que ela volta.

**CA-11 — CORS.** Nas duas APIs, a consulta prévia (`OPTIONS`) de `http://localhost:4200` para `PATCH /tarefas/1` é aceita, e a de outra origem é recusada.

**CA-12 — As duas APIs.** O fluxo criar, editar, concluir e excluir funciona no navegador com Spring e com Grails, mudando só a configuração.

**CA-13 — Uso.** As telas funcionam por teclado e em 375 px de largura, sem rolagem horizontal.

**CA-14 — Execução documentada.** Seguindo só o README, em um clone limpo, o front-end sobe e conversa com a API.

CA-01 a CA-11 têm teste automatizado, com a API simulada nos do front-end. CA-12 a CA-14, e o CA-10 com a API de verdade, são conferidos manualmente.

## 6. Impacto no que já existe

| Item atual | Impacto |
| --- | --- |
| Contrato, regras e tabelas das duas APIs | sem impacto |
| Configuração do Grails e do Spring | ganha CORS e a variável `FRONTEND_URL`, com testes |
| Chamadas por `curl` e Swagger | continuam iguais |
| `README.md` da raiz | ganha a seção do front-end e deixa de dizer que ele não faz parte do repositório |
| `spring/README.md` | ganha a variável `FRONTEND_URL` |
| `AGENTS.md` | passa a descrever `frontend/`, com comandos e convenções |

## 7. Fora do escopo

Esta feature **não** vai:

- mover os back-ends para uma pasta `backend/`;
- portar alarmes, Telegram, lembretes por e-mail ou mudança de status em massa;
- ter o quadro por status;
- ter usuários ou login: o enunciado cita a "Model de usuário", mas a API não a tem;
- paginar a lista ou criar filtro por período na API;
- importar as tarefas do `localStorage` da versão anterior;
- publicar o front-end em um servidor.

## 8. Decisões

Confirmadas pelo autor:

- Branch criada da `main`, depois do merge do Spring.
- Só a pasta `frontend/` é criada; os back-ends ficam onde estão.
- Integração por CORS, configurado nas duas APIs.
- Lista ordenável com filtros feitos pela API; a página inicial mostra a semana atual.
- A semana vai de segunda a domingo e inclui as concluídas. Tarefas vencidas de semanas anteriores aparecem só na lista.
- O front-end usa a API Spring por padrão.
- Criar e editar são páginas com rota própria, e não modais.
- Alarmes, e-mail e mudança em massa ficam de fora.
- CSS puro, com visual novo, sem biblioteca de componentes.
- Dependências novas: só as que o Angular CLI instala, dentro de `frontend/`.
- Commit e push por tarefa, feitos pelo agente depois da aprovação, sem assinatura de IA.
