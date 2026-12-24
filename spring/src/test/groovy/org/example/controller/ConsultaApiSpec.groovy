package org.example.controller

import org.example.model.StatusTarefa

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */
class ConsultaApiSpec extends ApiSpec {
    def "lista por prioridade decrescente, com desempate pelo id"() {
        given: "tarefas de prioridades 1, 5, 3 e 5"
        [1: 'A', 5: 'B', 3: 'C'].each { prioridade, nome -> gravada(name: nome, priority: prioridade) }
        gravada(name: 'D', priority: 5)

        when: "a lista é pedida sem parâmetros"
        def resposta = chamar('GET', '/tarefas')

        then: "200 na ordem 5, 5, 3, 1"
        resposta.statusCode() == 200
        ler(resposta)*.name == ['B', 'D', 'C', 'A']
    }

    def "filtra as TODO e ordena pela data mais próxima"() {
        given: "tarefas variadas"
        gravada(name: 'longe', status: StatusTarefa.TODO, date: LocalDateTime.of(2030, 3, 1, 10, 0))
        gravada(name: 'perto', status: StatusTarefa.TODO, date: LocalDateTime.of(2030, 2, 1, 10, 0))
        gravada(name: 'feita', status: StatusTarefa.DONE)

        expect: "só as TODO, da mais próxima para a mais distante"
        ler(chamar('GET', '/tarefas?status=TODO&ordenarPor=date'))*.name == ['perto', 'longe']
    }

    def "devolve lista vazia quando nada atende a #rota"() {
        when: "não há tarefa que atenda"
        def resposta = chamar('GET', rota)

        then: "200 com a lista vazia"
        resposta.statusCode() == 200
        ler(resposta) == []

        where:
        rota << ['/tarefas', '/tarefas?categoria=Outra', '/categorias']
    }

    def "recusa a consulta #consulta"() {
        when: "o parâmetro é inválido"
        def resposta = chamar('GET', "/tarefas?$consulta")

        then: "400 com o parâmetro e o motivo"
        resposta.statusCode() == 400
        ler(resposta).mensagem == 'Consulta inválida'
        errosPorCampo(resposta) == [(campo): mensagem]

        where:
        consulta                       || campo        | mensagem
        'ordenarPor=xyz'               || 'ordenarPor' | 'ordenarPor deve ser priority, date ou name'
        'direcao=xyz'                  || 'direcao'    | 'direcao deve ser asc ou desc'
        'status=ABC'                   || 'status'     | 'status deve ser BACKLOG, TODO, DOING ou DONE'
        'prioridade=9'                 || 'prioridade' | 'prioridade deve ser um número inteiro de 1 a 5'
        'categoria=Casa&categoria=Bar' || 'categoria'  | 'categoria deve ser informada uma única vez'
    }

    def "busca uma tarefa com todos os campos do contrato"() {
        given: "uma tarefa gravada"
        def id = gravada(status: StatusTarefa.DOING).id

        when: "ela é buscada"
        def resposta = chamar('GET', "/tarefas/$id")

        then: "200 com os campos no formato do contrato"
        resposta.statusCode() == 200
        ler(resposta) == [id: id as int, name: 'Certificado', description: 'Entregar', date: '2030-01-20T18:00',
                          priority: 3, category: 'Estudos', status: 'DOING']
    }

    def "responde #codigo a #metodo #rota"() {
        when: "a rota, o id ou o verbo não existe"
        def resposta = chamar(metodo, rota)

        then: "o corpo segue o formato de erro"
        resposta.statusCode() == codigo
        ler(resposta) == [mensagem: mensagem, erros: []]

        where:
        metodo   | rota                            || codigo | mensagem
        'GET'    | '/tarefas/999999'               || 404    | 'Tarefa não encontrada'
        'GET'    | '/tarefas/abc'                  || 404    | 'Recurso não encontrado'
        'GET'    | '/tarefas/99999999999999999999' || 404    | 'Recurso não encontrado'
        'GET'    | '/outra'                        || 404    | 'Recurso não encontrado'
        'DELETE' | '/categorias'                   || 405    | 'Método não permitido para este recurso'
    }

    def "lista as categorias em ordem alfabética"() {
        given: "duas categorias fora de ordem"
        gravada(category: 'trabalho')
        gravada(category: 'Estudos')

        when: "elas são pedidas"
        def categorias = ler(chamar('GET', '/categorias'))

        then: "cada uma traz id e nome"
        categorias*.nome == ['Estudos', 'trabalho']
        categorias.every { it.keySet() == ['id', 'nome'] as Set && it.id }
    }
}
