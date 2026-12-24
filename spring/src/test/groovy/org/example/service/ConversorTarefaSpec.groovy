package org.example.service

import org.example.model.StatusTarefa
import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */
class ConversorTarefaSpec extends Specification {
    def "converte os campos válidos sem alterar os textos"() {
        when: "o corpo tem todos os campos"
        def conversor = new ConversorTarefa([name: ' Certificado ', description: 'Entregar', date: '2030-12-29T18:00',
                                             priority: 5, category: 'Estudos', status: 'TODO'])

        then: "cada valor tem o tipo do modelo e não há erros"
        conversor.erros.isEmpty()
        conversor.valor('name', String).get() == ' Certificado '
        conversor.valor('date', LocalDateTime).get() == LocalDateTime.of(2030, 12, 29, 18, 0)
        conversor.valor('priority', Integer).get() == 5
        conversor.valor('status', StatusTarefa).get() == StatusTarefa.TODO
    }

    def "ignora campo ausente e chave desconhecida"() {
        when: "o corpo só tem id e uma chave que não existe"
        def conversor = new ConversorTarefa([id: 99, outra: 'x'])

        then: "não há valor nem erro"
        conversor.erros.isEmpty()
        conversor.valor('name', String).empty
    }

    def "recusa #campo com o valor #valor: #erro"() {
        expect: "o erro do campo e nenhum valor"
        def conversor = new ConversorTarefa([(campo): valor])
        conversor.erros == [(campo): erro]
        conversor.valor(campo, Object).empty

        where:
        campo         | valor                       || erro
        'name'        | null                        || 'nullable'
        'name'        | '   '                       || 'emBranco'
        'name'        | 10                          || 'tipoInvalido'
        'description' | null                        || 'nullable'
        'description' | ''                          || 'emBranco'
        'description' | ['a']                       || 'tipoInvalido'
        'category'    | null                        || 'nullable'
        'category'    | ' '                         || 'emBranco'
        'category'    | true                        || 'tipoInvalido'
        'date'        | null                        || 'nullable'
        'date'        | '2030-02-30T10:00'          || 'tipoInvalido'
        'date'        | '2030-12-29'                || 'tipoInvalido'
        'date'        | '2030-12-29T18:00:00'       || 'tipoInvalido'
        'date'        | '+999999999-12-29T18:00'    || 'tipoInvalido'
        'date'        | 20301229                    || 'tipoInvalido'
        'priority'    | null                        || 'nullable'
        'priority'    | 0                           || 'foraDaFaixa'
        'priority'    | 6                           || 'foraDaFaixa'
        'priority'    | 99999999999L                || 'foraDaFaixa'
        'priority'    | 99999999999999999999G       || 'foraDaFaixa'
        'priority'    | 2.5d                        || 'tipoInvalido'
        'priority'    | '5'                         || 'tipoInvalido'
        'status'      | null                        || 'nullable'
        'status'      | 'todo'                      || 'tipoInvalido'
        'status'      | 1                           || 'tipoInvalido'
    }
}
