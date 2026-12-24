package org.example

import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */
class ConsultaTarefasSpec extends Specification {
    def "com #parametros a ordenação é #campo #direcao"() {
        when: "a consulta é montada"
        def consulta = new ConsultaTarefas(parametros)

        then: "a direção padrão depende do campo"
        consulta.ordenarPor == campo
        consulta.direcao == direcao

        where:
        parametros                               | campo      | direcao
        [:]                                      | 'priority' | 'desc'
        [ordenarPor: 'priority']                 | 'priority' | 'desc'
        [ordenarPor: 'date']                     | 'date'     | 'asc'
        [ordenarPor: 'name']                     | 'name'     | 'asc'
        [ordenarPor: 'date', direcao: 'desc']    | 'date'     | 'desc'
        [direcao: 'asc']                         | 'priority' | 'asc'
    }

    def "converte os filtros"() {
        when: "a consulta recebe os três filtros"
        def consulta = new ConsultaTarefas([categoria: 'Estudos', prioridade: '5', status: 'TODO'])

        then: "os valores ficam nos tipos do domínio"
        consulta.categoria == 'Estudos'
        consulta.prioridade == 5
        consulta.status == StatusTarefa.TODO
    }

    def "o parâmetro #nome com #valor é recusado"() {
        when: "a consulta é montada"
        new ConsultaTarefas([(nome): valor])

        then: "o erro aponta o parâmetro"
        def erro = thrown(ConsultaInvalidaException)
        erro.erros.keySet() == [nome] as Set

        where:
        nome         | valor
        'ordenarPor' | 'xyz'
        'ordenarPor' | ''
        'direcao'    | 'cima'
        'status'     | 'ABC'
        'status'     | ['TODO', 'DONE'] as String[]
        'categoria'  | ['a', 'b'] as String[]
        'prioridade' | '9'
        'prioridade' | '0'
        'prioridade' | 'alta'
        'prioridade' | '99999999999'
    }
}
