package org.example

import grails.testing.mixin.integration.Integration

/**
 * @author Guilherme Lima Conte
 */
@Integration
class ConsultaApiSpec extends ApiSpec {
    def "GET /tarefas sem tarefas devolve lista vazia"() {
        when: "a lista é pedida"
        def resposta = chamar('GET', '/tarefas')

        then: "200 com lista vazia em JSON"
        resposta.statusCode() == 200
        resposta.headers().firstValue('Content-Type').get().toLowerCase() == 'application/json;charset=utf-8'
        json(resposta) == []
    }

    def "GET /tarefas lista por prioridade decrescente"() {
        given: "tarefas de prioridade 1, 5 e 3"
        [1, 5, 3].each { tarefaService.criar(corpo(priority: it)) }

        expect: "a ordem é 5, 3, 1"
        json(chamar('GET', '/tarefas'))*.priority == [5, 3, 1]
    }

    def "GET /tarefas filtra por status e ordena por data"() {
        given: "tarefas variadas"
        tarefaService.criar(corpo(name: 'depois', status: 'TODO', date: AMANHA.plusDays(3).toString()))
        tarefaService.criar(corpo(name: 'antes', status: 'TODO'))
        tarefaService.criar(corpo(name: 'feita', status: 'DONE'))

        expect: "só as TODO, da mais próxima para a mais distante"
        json(chamar('GET', '/tarefas?status=TODO&ordenarPor=date'))*.name == ['antes', 'depois']
    }

    def "GET /tarefas?#consulta devolve 400 apontando #campo"() {
        when: "a consulta tem parâmetro inválido"
        def resposta = chamar('GET', "/tarefas?$consulta")

        then: "o erro diz qual parâmetro corrigir"
        resposta.statusCode() == 400
        with(json(resposta)) {
            mensagem == 'Consulta inválida'
            erros*.campo == [campo]
            erros[0].mensagem == texto
        }

        where:
        consulta                  | campo        | texto
        'ordenarPor=xyz'          | 'ordenarPor' | 'ordenarPor deve ser priority, date ou name'
        'direcao=cima'            | 'direcao'    | 'direcao deve ser asc ou desc'
        'status=ABC'              | 'status'     | 'status deve ser BACKLOG, TODO, DOING ou DONE'
        'prioridade=9'            | 'prioridade' | 'prioridade deve ser um número inteiro de 1 a 5'
        'categoria=a&categoria=b' | 'categoria'  | 'categoria deve ser informada uma única vez'
    }

    def "GET /tarefas/id devolve todos os campos no formato do contrato"() {
        given: "uma tarefa gravada"
        def id = tarefaService.criar(corpo(name: 'Ação "çedilha" <b>')).id

        when: "ela é buscada"
        def resposta = chamar('GET', "/tarefas/$id")

        then: "o corpo tem exatamente as chaves do contrato"
        resposta.statusCode() == 200
        json(resposta) == [
                id      : id.intValue(), name: 'Ação "çedilha" <b>', description: 'Certificado',
                date    : ConversorTarefa.FORMATO_DATA.format(AMANHA), priority: 3,
                category: 'Estudos', status: 'BACKLOG'
        ]
    }

    def "GET /tarefas/#id devolve 404"() {
        when: "o endereço não corresponde a uma tarefa"
        def resposta = chamar('GET', "/tarefas/$id")

        then: "o corpo segue o formato de erro"
        resposta.statusCode() == 404
        json(resposta).mensagem
        json(resposta).erros == []

        where:
        id << ['999999', 'abc', '99999999999999999999']
    }

    def "GET /categorias devolve as cadastradas em ordem alfabética"() {
        given: "duas categorias"
        ['trabalho', 'Casa'].each { tarefaService.criar(corpo(category: it)) }

        when: "a lista é pedida"
        def resposta = chamar('GET', '/categorias')

        then: "cada uma tem id e nome"
        resposta.statusCode() == 200
        json(resposta)*.nome == ['Casa', 'trabalho']
        json(resposta).every { it.keySet() == ['id', 'nome'] as Set }
    }
}
