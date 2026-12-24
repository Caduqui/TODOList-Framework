package org.example

import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */
class ConversorTarefaSpec extends Specification {
    def "converte os campos enviados e ignora id e chaves desconhecidas"() {
        when: "um corpo com campos conhecidos e desconhecidos é convertido"
        def conversor = new ConversorTarefa([
                id: 99, name: ' Curso ', date: '2026-12-29T18:00', priority: 5, status: 'DOING', cor: 'azul'
        ])

        then: "só os campos da tarefa enviados aparecem, já nos tipos do domínio"
        conversor.valores == [
                name: ' Curso ', date: LocalDateTime.of(2026, 12, 29, 18, 0), priority: 5, status: StatusTarefa.DOING
        ]
        conversor.erros.isEmpty()
    }

    def "#campo com #valor gera o erro #codigo"() {
        when: "o valor é convertido"
        def conversor = new ConversorTarefa([(campo): valor])

        then: "o campo tem erro e não tem valor"
        conversor.erros == [(campo): codigo]
        !conversor.valores.containsKey(campo)

        where:
        campo         | valor                 | codigo
        'name'        | 10                    | 'tipoInvalido'
        'description' | [a: 1]                | 'tipoInvalido'
        'category'    | false                 | 'tipoInvalido'
        'category'    | '  '                  | 'emBranco'
        'date'        | '2026-02-30T10:00'    | 'tipoInvalido'
        'date'        | '2026-12-29'          | 'tipoInvalido'
        'date'        | '2026-12-29T18:00:00' | 'tipoInvalido'
        'date'        | 20261229              | 'tipoInvalido'
        'priority'    | 'alta'                | 'tipoInvalido'
        'priority'    | '5'                   | 'tipoInvalido'
        'priority'    | 2.5                   | 'tipoInvalido'
        'priority'    | 9999999999            | 'foraDaFaixa'
        'status'      | 'done'                | 'tipoInvalido'
        'status'      | 1                     | 'tipoInvalido'
    }

    def "null é mantido como valor enviado"() {
        when: "o corpo traz um campo nulo"
        def conversor = new ConversorTarefa([name: null])

        then: "quem valida a obrigatoriedade é o domínio"
        conversor.valores == [name: null]
        conversor.erros.isEmpty()
    }
}
