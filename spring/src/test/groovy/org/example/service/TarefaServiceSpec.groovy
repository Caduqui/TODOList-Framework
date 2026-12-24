package org.example.service

import org.example.IntegracaoSpec
import org.example.exception.TarefaInvalidaException
import org.example.exception.TarefaNaoEncontradaException
import org.example.model.StatusTarefa
import org.springframework.beans.factory.annotation.Autowired

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */
class TarefaServiceSpec extends IntegracaoSpec {
    static final LocalDateTime ONTEM = AGORA.minusDays(1).withSecond(0)

    @Autowired
    TarefaService servico

    def "cria com BACKLOG quando o status é #descricao"() {
        when: "a tarefa é criada"
        def tarefa = servico.criar(corpo(status))

        then: "ela é gravada em BACKLOG"
        tarefaRepository.findById(tarefa.id).get().status == StatusTarefa.BACKLOG

        where:
        descricao | status
        'ausente' | [:]
        'nulo'    | [status: null]
    }

    def "aceita o minuto atual e recusa o anterior"() {
        when: "o término é no minuto atual"
        servico.criar(corpo(date: '2030-01-10T12:00'))

        then: "a tarefa é aceita"
        noExceptionThrown()

        when: "o término é um minuto antes"
        servico.criar(corpo(date: '2030-01-10T11:59'))

        then: "a tarefa é recusada"
        def recusa = thrown(TarefaInvalidaException)
        recusa.erros == [date: 'noPassado']
    }

    def "informa todos os erros, na ordem dos campos, e não grava nada"() {
        when: "o corpo tem vários erros e uma categoria nova"
        servico.criar(corpo(date: '2020-01-01T10:00', name: ' ', priority: 6))

        then: "todos aparecem"
        def excecao = thrown(TarefaInvalidaException)
        excecao.erros == [name: 'emBranco', date: 'noPassado', priority: 'foraDaFaixa']
        excecao.erros.keySet().toList() == ['name', 'date', 'priority']

        and: "nem a tarefa nem a categoria foram gravadas"
        tarefaRepository.count() == 0
        categoriaRepository.count() == 0
    }

    def "reaproveita a categoria com outra caixa"() {
        given: "uma tarefa em Estudos"
        gravada()

        expect: "a nova tarefa usa o nome já cadastrado"
        servico.criar(corpo(category: 'ESTUDOS')).category.nome == 'Estudos'
        categoriaRepository.count() == 1
    }

    def "conclui uma tarefa vencida sem mudar os outros campos"() {
        given: "uma tarefa vencida"
        def id = gravada(date: ONTEM).id

        when: "só o status é alterado"
        servico.alterar(id, [status: 'DONE'])

        then: "o resto continua igual"
        with(tarefaRepository.findById(id).get()) {
            status == StatusTarefa.DONE
            name == 'Certificado'
            date == ONTEM
            category.nome == 'Estudos'
        }
    }

    def "em uma tarefa vencida, a mesma data é aceita e outra data passada é recusada"() {
        given: "uma tarefa vencida"
        def id = gravada(date: ONTEM).id

        when: "a data enviada é a mesma"
        servico.substituir(id, corpo(date: '2030-01-09T12:00', status: 'TODO', name: 'Novo'))

        then: "a edição é gravada"
        tarefaRepository.findById(id).get().name == 'Novo'

        when: "a data muda para outra já passada"
        servico.alterar(id, [date: '2030-01-08T12:00'])

        then: "a edição é recusada"
        def recusa = thrown(TarefaInvalidaException)
        recusa.erros == [date: 'noPassado']
    }

    def "substituir exige todos os campos, inclusive o status"() {
        given: "uma tarefa gravada"
        def id = gravada().id

        when: "o corpo está vazio"
        servico.substituir(id, [:])

        then: "todos os campos são cobrados"
        def recusa = thrown(TarefaInvalidaException)
        recusa.erros.keySet().toList() == ConversorTarefa.CAMPOS
    }

    def "filtra por #parametros"() {
        given: "tarefas variadas"
        gravada(name: 'A', category: 'Estudos', priority: 5, status: StatusTarefa.TODO)
        gravada(name: 'B', category: 'Casa', priority: 5, status: StatusTarefa.DONE)
        gravada(name: 'C', category: 'Estudos', priority: 1, status: StatusTarefa.DONE)

        expect: "só as que atendem a todos os filtros"
        servico.listar(new ConsultaTarefas(parametros))*.name == nomes

        where:
        parametros                                  || nomes
        [:]                                         || ['A', 'B', 'C']
        [categoria: ['ESTUDOS']]                    || ['A', 'C']
        [prioridade: ['5']]                         || ['A', 'B']
        [status: ['DONE']]                          || ['B', 'C']
        [categoria: ['estudos'], status: ['DONE']]  || ['C']
        [categoria: ['Outra']]                      || []
    }

    def "exclui a tarefa e mantém a categoria"() {
        given: "uma tarefa gravada"
        def id = gravada().id

        when: "ela é excluída"
        servico.excluir(id)

        then: "a categoria continua"
        tarefaRepository.count() == 0
        categoriaRepository.count() == 1

        when: "ela é excluída de novo"
        servico.excluir(id)

        then: "não é encontrada"
        thrown(TarefaNaoEncontradaException)
    }
}
