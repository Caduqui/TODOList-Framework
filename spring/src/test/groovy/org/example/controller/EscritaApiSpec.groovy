package org.example.controller

import org.example.model.StatusTarefa

/**
 * @author Guilherme Lima Conte
 */
class EscritaApiSpec extends ApiSpec {
    def "cria a tarefa e informa onde ela está"() {
        when: "o corpo é válido, sem status, com id e chave desconhecida"
        def resposta = chamar('POST', '/tarefas', corpo(id: 77, outra: 'x', name: ' Certificação '))

        then: "201 com a tarefa em BACKLOG, sem trim, e o id gerado pelo servidor"
        resposta.statusCode() == 201
        def tarefa = ler(resposta)
        tarefa == [id: tarefa.id, name: ' Certificação ', description: 'Entregar', date: '2030-01-20T18:00',
                   priority: 3, category: 'Estudos', status: 'BACKLOG']
        tarefa.id == tarefaRepository.findAll().first().id

        and: "o Location leva à tarefa"
        resposta.headers().firstValue('Location').get() == "http://localhost:$porta/tarefas/$tarefa.id"
        ler(chamar('GET', "/tarefas/$tarefa.id")) == tarefa
    }

    def "recusa a criação com todos os erros de uma vez"() {
        when: "o nome está em branco e a prioridade é 6"
        def resposta = chamar('POST', '/tarefas', corpo(name: '  ', priority: 6))

        then: "422 com os dois erros"
        resposta.statusCode() == 422
        ler(resposta) == [mensagem: 'Tarefa inválida', erros: [
                [campo: 'name', mensagem: 'Nome é obrigatório'],
                [campo: 'priority', mensagem: 'Prioridade deve ser entre 1 e 5']
        ]]

        and: "nada é gravado"
        tarefaRepository.count() == 0
        categoriaRepository.count() == 0
    }

    def "recusa #campo com o JSON #valor"() {
        when: "o campo tem tipo ou valor inválido"
        def resposta = chamar('POST', '/tarefas', json.writeValueAsString(corpo()).replaceFirst(
                /"$campo":("[^"]*"|\d+)/, "\"$campo\":$valor"))

        then: "422 no campo"
        resposta.statusCode() == 422
        errosPorCampo(resposta) == [(campo): mensagem]

        where:
        campo      | valor                || mensagem
        'date'     | '"2030-02-30T10:00"' || 'Data de término deve ser uma data existente no formato aaaa-mm-ddThh:mm'
        'date'     | '"2030-12-29"'       || 'Data de término deve ser uma data existente no formato aaaa-mm-ddThh:mm'
        'date'     | '"2030-01-10T11:59"' || 'Data de término não pode ser anterior ao momento atual'
        'priority' | '"5"'                || 'Prioridade deve ser um número inteiro'
        'priority' | '2.5'                || 'Prioridade deve ser um número inteiro'
        'priority' | '99999999999999999'  || 'Prioridade deve ser entre 1 e 5'
        'name'     | '10'                 || 'Nome deve ser um texto'
        'category' | 'null'               || 'Categoria é obrigatória'
    }

    def "toda recusa possível tem um texto em português"() {
        expect: "a resposta nunca é 500"
        def resposta = chamar('POST', '/tarefas', [name: valor, description: valor, date: valor, priority: valor,
                                                   category: valor, status: valor])
        resposta.statusCode() == 422
        ler(resposta).erros.every { it.mensagem }

        where:
        valor << [null, ' ', true, [], [:], 0]
    }

    def "responde 400 ao corpo #texto"() {
        when: "o corpo não é um objeto JSON"
        def resposta = chamar('POST', '/tarefas', texto)

        then: "o corpo segue o formato de erro"
        resposta.statusCode() == 400
        ler(resposta) == [mensagem: 'O corpo da requisição deve ser um objeto JSON válido', erros: []]

        where:
        texto << ['{"name":', '[]', '"texto"', 'null', '']
    }

    def "responde 415 a #metodo com corpo que não é JSON"() {
        when: "o Content-Type é outro"
        def resposta = chamar(metodo, rota, '{}', 'text/plain')

        then: "o corpo segue o formato de erro"
        resposta.statusCode() == 415
        ler(resposta) == [mensagem: 'O corpo da requisição deve ser enviado como application/json', erros: []]

        where:
        metodo  | rota
        'POST'  | '/tarefas'
        'PUT'   | '/tarefas/1'
        'PATCH' | '/tarefas/1'
    }

    def "substitui todos os campos"() {
        given: "uma tarefa gravada"
        def id = gravada().id
        def novo = [name: 'Novo', description: 'Outra', date: '2030-02-01T08:30', priority: 1, category: 'Casa', status: 'DOING']

        when: "todos os campos são enviados"
        def resposta = chamar('PUT', "/tarefas/$id", novo)

        then: "200, e a busca seguinte traz os novos valores"
        resposta.statusCode() == 200
        ler(resposta) == [id: id as int] + novo
        ler(chamar('GET', "/tarefas/$id")) == [id: id as int] + novo
    }

    def "a substituição cobra o status"() {
        given: "uma tarefa gravada"
        def id = gravada().id

        when: "o status não é enviado"
        def resposta = chamar('PUT', "/tarefas/$id", corpo())

        then: "422 no status"
        resposta.statusCode() == 422
        errosPorCampo(resposta) == [status: 'Status é obrigatório']
    }

    def "conclui uma tarefa vencida e só o status muda"() {
        given: "uma tarefa vencida"
        def id = gravada(date: AGORA.minusDays(3)).id
        def antes = ler(chamar('GET', "/tarefas/$id"))

        when: "o status é alterado"
        def resposta = chamar('PATCH', "/tarefas/$id", [status: 'DONE'])

        then: "200, com o resto igual"
        resposta.statusCode() == 200
        ler(chamar('GET', "/tarefas/$id")) == antes + [status: 'DONE']
    }

    def "a alteração parcial com #descricao responde #codigo e não muda a tarefa"() {
        given: "uma tarefa gravada"
        def id = gravada(status: StatusTarefa.TODO).id
        def antes = ler(chamar('GET', "/tarefas/$id"))

        expect: "o código do caso, com a tarefa intacta"
        chamar('PATCH', "/tarefas/$id", alteracao).statusCode() == codigo
        ler(chamar('GET', "/tarefas/$id")) == antes

        where:
        descricao                  | alteracao                    || codigo
        'corpo vazio'              | [:]                          || 200
        'nome nulo'                | [name: null]                 || 422
        'um campo bom e outro não' | [name: 'Novo', priority: 9]  || 422
    }

    def "exclui a tarefa uma única vez"() {
        given: "uma tarefa gravada"
        def id = gravada().id

        when: "ela é excluída"
        def resposta = chamar('DELETE', "/tarefas/$id")

        then: "204 sem corpo"
        resposta.statusCode() == 204
        resposta.body().empty

        and: "ela não existe mais"
        chamar('GET', "/tarefas/$id").statusCode() == 404
        chamar('DELETE', "/tarefas/$id").statusCode() == 404
    }

    def "responde 404 a #metodo de um id inexistente"() {
        expect: "a tarefa não é encontrada, mesmo com corpo inválido"
        def resposta = chamar(metodo, '/tarefas/999999', [name: ''])
        resposta.statusCode() == 404
        ler(resposta).mensagem == 'Tarefa não encontrada'

        where:
        metodo << ['PUT', 'PATCH']
    }

    def "não repete a categoria com outra caixa"() {
        given: "uma tarefa em Estudos"
        chamar('POST', '/tarefas', corpo())

        when: "outra é criada em estudos"
        def tarefa = ler(chamar('POST', '/tarefas', corpo(category: 'estudos')))

        then: "a categoria continua uma só, com o nome já cadastrado"
        tarefa.category == 'Estudos'
        ler(chamar('GET', '/categorias'))*.nome == ['Estudos']
    }

    def "aceita a barra no fim da rota"() {
        when: "a tarefa é criada em /tarefas/"
        def resposta = chamar('POST', '/tarefas/', corpo())
        def id = ler(resposta).id

        then: "ela é criada, e o Location não repete a barra"
        resposta.statusCode() == 201
        resposta.headers().firstValue('Location').get() == "http://localhost:$porta/tarefas/$id"

        and: "a listagem e a busca também respondem"
        ler(chamar('GET', '/tarefas/'))*.id == [id]
        chamar('GET', "/tarefas/$id/").statusCode() == 200
    }
}
