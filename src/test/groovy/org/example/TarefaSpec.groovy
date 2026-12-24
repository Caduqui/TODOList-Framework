package org.example

import grails.testing.gorm.DataTest
import spock.lang.Specification

import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * @author Guilherme Lima Conte
 */
class TarefaSpec extends Specification implements DataTest {
    static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 23, 10, 30, 45)

    void setupSpec() {
        mockDomains(Tarefa, Categoria)
    }

    private static Clock relogioEm(LocalDateTime momento) {
        Clock.fixed(momento.toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    }

    // O construtor por mapa faz binding: aplica trim e ignora o relógio, que é transiente.
    private static Tarefa novaTarefa(Map valores = [:]) {
        def tarefa = new Tarefa()
        def padrao = [
                name       : 'Certificado de curso',
                description: 'Entregar o certificado',
                date       : AGORA.plusDays(1),
                priority   : 3,
                category   : new Categoria(nome: 'Estudos'),
                relogio    : relogioEm(AGORA)
        ]
        (padrao + valores).each { campo, valor -> tarefa[campo] = valor }
        tarefa
    }

    def "tarefa válida começa em BACKLOG"() {
        given: "uma tarefa sem status informado"
        def tarefa = novaTarefa()

        expect: "a tarefa é válida e usa o status inicial"
        tarefa.validate()
        tarefa.status == StatusTarefa.BACKLOG
    }

    def "o campo #campo é obrigatório"() {
        given: "uma tarefa sem o campo"
        def tarefa = novaTarefa((campo): null)

        expect: "o único erro é o do campo"
        !tarefa.validate()
        tarefa.errors.fieldErrors*.field == [campo]

        where:
        campo << ['name', 'description', 'date', 'priority', 'category', 'status']
    }

    def "o texto '#texto' em #campo é recusado"() {
        given: "uma tarefa com texto sem conteúdo"
        def tarefa = novaTarefa((campo): texto)

        expect: "o campo é recusado"
        !tarefa.validate()
        tarefa.errors[campo].code == 'emBranco'

        where:
        [campo, texto] << [['name', 'description'], ['', '   ', '\t\n']].combinations()
    }

    def "o texto é mantido como foi enviado, sem trim"() {
        given: "uma tarefa com espaços nas pontas do nome"
        def tarefa = novaTarefa(name: '  Curso  ')

        expect: "o nome não é alterado"
        tarefa.validate()
        tarefa.name == '  Curso  '
    }

    def "prioridade #prioridade tem validade #valida"() {
        given: "uma tarefa com a prioridade"
        def tarefa = novaTarefa(priority: prioridade)

        expect: "só a faixa de 1 a 5 é aceita"
        tarefa.validate() == valida

        where:
        prioridade | valida
        0          | false
        1          | true
        5          | true
        6          | false
    }

    def "na criação, a data #data tem validade #valida"() {
        given: "uma tarefa com a data"
        def tarefa = novaTarefa(date: data)

        expect: "a comparação com agora vai só até o minuto"
        tarefa.validate() == valida

        where:
        data                                    | valida
        LocalDateTime.of(2026, 12, 23, 10, 29)  | false
        LocalDateTime.of(2026, 12, 23, 10, 30)  | true
        LocalDateTime.of(2026, 12, 23, 10, 31)  | true
    }

    def "tarefa vencida pode ser alterada quando a data não muda"() {
        given: "uma tarefa gravada que já venceu"
        def tarefa = novaTarefa().save(flush: true, failOnError: true)
        tarefa.relogio = relogioEm(AGORA.plusDays(10))

        when: "outros campos mudam e a mesma data é atribuída"
        tarefa.status = StatusTarefa.DONE
        tarefa.date = AGORA.plusDays(1)

        then: "a tarefa continua válida"
        tarefa.validate()
    }

    def "tarefa gravada não pode mudar para uma data no passado"() {
        given: "uma tarefa gravada"
        def tarefa = novaTarefa().save(flush: true, failOnError: true)

        when: "a data muda para o passado"
        tarefa.date = AGORA.minusDays(1)

        then: "a data é recusada"
        !tarefa.validate()
        tarefa.errors['date'].code == 'noPassado'
    }
}
