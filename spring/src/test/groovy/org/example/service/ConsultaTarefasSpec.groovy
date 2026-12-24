package org.example.service

import org.example.exception.ConsultaInvalidaException
import org.springframework.data.domain.Sort
import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */
class ConsultaTarefasSpec extends Specification {
    def "ordena por #campo #direcao quando a URL traz #parametros"() {
        expect: "a ordenação pedida, com desempate pelo id crescente"
        new ConsultaTarefas(parametros).ordenacao == Sort.by(new Sort.Order(direcao, campo), Sort.Order.asc('id'))

        where:
        parametros                                  || campo      | direcao
        [:]                                         || 'priority' | Sort.Direction.DESC
        [ordenarPor: ['priority']]                  || 'priority' | Sort.Direction.DESC
        [ordenarPor: ['date']]                      || 'date'     | Sort.Direction.ASC
        [ordenarPor: ['name']]                      || 'name'     | Sort.Direction.ASC
        [ordenarPor: ['name'], direcao: ['desc']]   || 'name'     | Sort.Direction.DESC
        [direcao: ['asc']]                          || 'priority' | Sort.Direction.ASC
    }

    def "recusa #parametros"() {
        when: "a consulta é lida"
        new ConsultaTarefas(parametros)

        then: "todos os parâmetros inválidos são informados"
        def excecao = thrown(ConsultaInvalidaException)
        excecao.erros == invalidos.collectEntries { [it, 'invalido'] }

        where:
        parametros                                  || invalidos
        [ordenarPor: ['xyz']]                       || ['ordenarPor']
        [direcao: ['ASC']]                          || ['direcao']
        [status: ['ABC']]                           || ['status']
        [prioridade: ['9']]                         || ['prioridade']
        [prioridade: ['']]                          || ['prioridade']
        [categoria: ['Casa', 'Estudos']]            || ['categoria']
        [status: ['TODO', 'DONE']]                  || ['status']
        [prioridade: ['x'], ordenarPor: ['id']]     || ['prioridade', 'ordenarPor']
    }
}
