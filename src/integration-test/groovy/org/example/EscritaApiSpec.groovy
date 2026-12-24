package org.example

import grails.testing.mixin.integration.Integration

/**
 * @author Guilherme Lima Conte
 */
@Integration
class EscritaApiSpec extends ApiSpec {
    private Map criada(Map valores = [:]) {
        json(chamar('POST', '/tarefas', corpo(valores))) as Map
    }

    private Map buscada(Object id) {
        json(chamar('GET', "/tarefas/$id")) as Map
    }

    def "POST /tarefas cria em BACKLOG e aponta o endereço da tarefa"() {
        when: "um corpo válido sem status é enviado"
        def resposta = chamar('POST', '/tarefas', corpo(name: ' Ação '))

        then: "201 com a tarefa e o Location"
        resposta.statusCode() == 201
        def tarefa = json(resposta)
        tarefa.status == 'BACKLOG'
        tarefa.name == ' Ação '
        resposta.headers().firstValue('Location').get() == "http://localhost:$serverPort/tarefas/$tarefa.id"

        and: "a busca devolve a mesma tarefa"
        buscada(tarefa.id) == tarefa
    }

    def "POST /tarefas inválida devolve 422 com todos os erros e não grava"() {
        when: "o nome está em branco e a prioridade é 6"
        def resposta = chamar('POST', '/tarefas', corpo(name: '  ', priority: 6))

        then: "os dois campos são apontados"
        resposta.statusCode() == 422
        json(resposta) == [
                mensagem: 'Tarefa inválida',
                erros   : [
                        [campo: 'name', mensagem: 'Nome é obrigatório'],
                        [campo: 'priority', mensagem: 'Prioridade deve ser entre 1 e 5']
                ]
        ]

        and: "nem a tarefa nem a categoria existem"
        json(chamar('GET', '/tarefas')) == []
        json(chamar('GET', '/categorias')) == []
    }

    def "#campo com #valor devolve 422 com '#texto'"() {
        when: "o corpo tem o valor inválido"
        def resposta = chamar('POST', '/tarefas', corpo((campo): valor))

        then: "a mensagem explica o campo"
        resposta.statusCode() == 422
        json(resposta).erros == [[campo: campo, mensagem: texto]]

        where:
        campo         | valor              | texto
        'name'        | null               | 'Nome é obrigatório'
        'name'        | 10                 | 'Nome deve ser um texto'
        'description' | null               | 'Descrição é obrigatória'
        'description' | ' '                | 'Descrição é obrigatória'
        'description' | [1]                | 'Descrição deve ser um texto'
        'date'        | null               | 'Data de término é obrigatória'
        'date'        | '2020-01-01T10:00' | 'Data de término não pode ser anterior ao momento atual'
        'date'        | '2026-02-30T10:00' | 'Data de término deve ser uma data existente no formato aaaa-mm-ddThh:mm'
        'priority'    | null               | 'Prioridade é obrigatória'
        'priority'    | 2.5                | 'Prioridade deve ser um número inteiro'
        'category'    | null               | 'Categoria é obrigatória'
        'category'    | ' '                | 'Categoria é obrigatória'
        'category'    | 1                  | 'Categoria deve ser um texto'
        'status'      | 'FEITO'            | 'Status deve ser BACKLOG, TODO, DOING ou DONE'
    }

    def "#metodo com corpo '#texto' devolve 400"() {
        given: "uma tarefa gravada"
        def id = criada().id

        when: "o corpo não é um objeto JSON"
        def resposta = chamar(metodo, metodo == 'POST' ? '/tarefas' : "/tarefas/$id", texto)

        then: "a requisição é recusada sem detalhe interno"
        resposta.statusCode() == 400
        json(resposta) == [mensagem: 'O corpo da requisição deve ser um objeto JSON válido', erros: []]

        where:
        [metodo, texto] << [['POST', 'PUT', 'PATCH'], ['{"name": ', '[]', '"texto"', '']].combinations()
    }

    def "PUT /tarefas/id substitui a tarefa e ignora o id do corpo"() {
        given: "uma tarefa gravada"
        def id = criada().id

        when: "todos os campos são enviados, com outro id"
        def novo = corpo(id: 999, name: 'Novo', category: 'Casa', priority: 1, status: 'DOING')
        def resposta = chamar('PUT', "/tarefas/$id", novo)

        then: "a resposta e a busca trazem os novos valores"
        resposta.statusCode() == 200
        json(resposta) == buscada(id)
        with(buscada(id)) {
            name == 'Novo'
            category == 'Casa'
            priority == 1
            status == 'DOING'
        }
    }

    def "PUT /tarefas/id sem status devolve 422"() {
        given: "uma tarefa gravada"
        def id = criada().id

        when: "o corpo não tem status"
        def resposta = chamar('PUT', "/tarefas/$id", corpo())

        then: "o status é cobrado"
        resposta.statusCode() == 422
        json(resposta).erros == [[campo: 'status', mensagem: 'Status é obrigatório']]
    }

    def "PATCH conclui uma tarefa vencida mudando só o status"() {
        given: "uma tarefa vencida"
        def id = criada().id
        LimpezaBanco.vencer(id as Long)
        def antes = buscada(id)

        when: "só o status é enviado"
        def resposta = chamar('PATCH', "/tarefas/$id", [status: 'DONE'])

        then: "o resto continua igual"
        resposta.statusCode() == 200
        json(resposta) == antes + [status: 'DONE']
        buscada(id) == json(resposta)
    }

    def "PATCH com objeto vazio não altera nada"() {
        given: "uma tarefa gravada"
        def tarefa = criada()

        when: "o corpo é {}"
        def resposta = chamar('PATCH', "/tarefas/$tarefa.id", [:])

        then: "200 com a mesma tarefa"
        resposta.statusCode() == 200
        json(resposta) == tarefa
    }

    def "DELETE exclui, e a repetição devolve 404"() {
        given: "uma tarefa gravada"
        def id = criada().id

        when: "ela é excluída"
        def resposta = chamar('DELETE', "/tarefas/$id")

        then: "204 sem corpo"
        resposta.statusCode() == 204
        resposta.body().isEmpty()

        and: "ela não existe mais"
        chamar('GET', "/tarefas/$id").statusCode() == 404
        chamar('DELETE', "/tarefas/$id").statusCode() == 404
    }

    def "#metodo em id inexistente devolve 404"() {
        expect: "o id é conferido antes dos campos"
        chamar(metodo, '/tarefas/999999', [:]).statusCode() == 404

        where:
        metodo << ['PUT', 'PATCH', 'DELETE']
    }

    def "categoria em outra caixa não é duplicada"() {
        given: "uma tarefa em Estudos"
        criada()

        when: "outra tarefa usa estudos"
        def segunda = criada(category: 'estudos')

        then: "a categoria é uma só"
        segunda.category == 'Estudos'
        json(chamar('GET', '/categorias'))*.nome == ['Estudos']
    }
}
