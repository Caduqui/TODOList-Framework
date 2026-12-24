package org.example

import grails.testing.mixin.integration.Integration
import org.springframework.beans.factory.annotation.Autowired
import spock.lang.Specification

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * @author Guilherme Lima Conte
 */
@Integration
class TarefaServiceSpec extends Specification {
    static final LocalDateTime AMANHA = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MINUTES)

    @Autowired
    TarefaService tarefaService
    @Autowired
    CategoriaService categoriaService

    void cleanup() {
        LimpezaBanco.limpar()
    }

    private static Map corpo(Map valores = [:]) {
        [name: 'Curso', description: 'Certificado', date: AMANHA.toString(), priority: 3, category: 'Estudos'] + valores
    }

    private List<String> nomes(Map parametros = [:]) {
        tarefaService.listar(new ConsultaTarefas(parametros))*.name
    }

    def "criar grava a tarefa em BACKLOG e cadastra a categoria"() {
        when: "uma tarefa é criada sem status"
        def id = tarefaService.criar(corpo()).id

        then: "ela é encontrada no banco"
        def tarefa = tarefaService.buscar(id)
        tarefa.name == 'Curso'
        tarefa.date == AMANHA
        tarefa.status == StatusTarefa.BACKLOG
        tarefa.category.nome == 'Estudos'
    }

    def "criar com erros informa todos de uma vez e não grava nada"() {
        when: "o corpo tem erros de conversão e de validação"
        tarefaService.criar(corpo(name: ' ', date: 'ontem', priority: 6, category: 'Nova'))

        then: "cada campo inválido aparece"
        def erro = thrown(TarefaInvalidaException)
        erro.erros == [name: 'emBranco', date: 'tipoInvalido', priority: 'foraDaFaixa']

        and: "nem a tarefa nem a categoria foram gravadas"
        nomes().isEmpty()
        categoriaService.listar().isEmpty()
    }

    def "criar com corpo vazio aponta os campos obrigatórios, exceto status"() {
        when: "o corpo não tem campos"
        tarefaService.criar([:])

        then: "status não é cobrado"
        def erro = thrown(TarefaInvalidaException)
        erro.erros.keySet() == ['name', 'description', 'date', 'priority', 'category'] as Set
    }

    def "categoria em outra caixa reaproveita a cadastrada"() {
        when: "duas tarefas usam a mesma categoria com caixas diferentes"
        tarefaService.criar(corpo())
        def segunda = tarefaService.criar(corpo(category: 'ESTUDOS'))

        then: "há uma só categoria, com o nome original"
        segunda.category.nome == 'Estudos'
        categoriaService.listar()*.nome == ['Estudos']
    }

    def "categorias saem em ordem alfabética e continuam sem tarefas"() {
        given: "tarefas em três categorias"
        def ids = ['trabalho', 'Casa', 'Estudos'].collect { tarefaService.criar(corpo(category: it)).id }

        when: "as tarefas são excluídas"
        ids.each { tarefaService.excluir(it) }

        then: "as categorias permanecem"
        categoriaService.listar()*.nome == ['Casa', 'Estudos', 'trabalho']
    }

    def "a listagem padrão é por prioridade decrescente, com empate pelo id"() {
        given: "tarefas com prioridades repetidas"
        [A: 1, B: 5, C: 3, D: 5].each { nome, prioridade ->
            tarefaService.criar(corpo(name: nome, priority: prioridade))
        }

        expect: "5 vem primeiro"
        nomes() == ['B', 'D', 'C', 'A']
        nomes(direcao: 'asc') == ['A', 'C', 'B', 'D']
    }

    def "ordena por data e por nome e combina filtros"() {
        given: "tarefas variadas"
        tarefaService.criar(corpo(name: 'B', date: AMANHA.plusDays(2).toString(), status: 'TODO', priority: 5))
        tarefaService.criar(corpo(name: 'C', date: AMANHA.toString(), status: 'TODO', category: 'Casa'))
        tarefaService.criar(corpo(name: 'A', date: AMANHA.plusDays(1).toString(), status: 'DONE', priority: 5))

        expect: "ordenação e filtros valem juntos"
        nomes(ordenarPor: 'date') == ['C', 'A', 'B']
        nomes(ordenarPor: 'date', direcao: 'desc') == ['B', 'A', 'C']
        nomes(ordenarPor: 'name') == ['A', 'B', 'C']
        nomes(status: 'TODO', ordenarPor: 'date') == ['C', 'B']
        nomes(categoria: 'estudos', prioridade: '5', status: 'TODO') == ['B']
        nomes(categoria: 'inexistente').isEmpty()
    }

    def "substituir troca todos os campos e exige status"() {
        given: "uma tarefa gravada"
        def id = tarefaService.criar(corpo()).id

        when: "todos os campos são enviados"
        tarefaService.substituir(id, corpo(name: 'Novo', category: 'Casa', status: 'DOING', priority: 1))

        then: "a busca devolve os novos valores"
        with(tarefaService.buscar(id)) {
            name == 'Novo'
            category.nome == 'Casa'
            status == StatusTarefa.DOING
            priority == 1
        }

        when: "o status não é enviado"
        tarefaService.substituir(id, corpo(name: 'Outro'))

        then: "a troca é recusada e nada muda"
        def erro = thrown(TarefaInvalidaException)
        erro.erros == [status: 'nullable']
        tarefaService.buscar(id).name == 'Novo'
    }

    def "alterar muda só o que foi enviado, mesmo com a tarefa vencida"() {
        given: "uma tarefa que venceu depois de criada"
        def id = tarefaService.criar(corpo()).id
        LimpezaBanco.vencer(id)

        when: "só o status é enviado"
        tarefaService.alterar(id, [status: 'DONE'])

        then: "os outros campos continuam iguais"
        def tarefa = tarefaService.buscar(id)
        tarefa.status == StatusTarefa.DONE
        tarefa.name == 'Curso'
        tarefa.category.nome == 'Estudos'
    }

    def "alterar com corpo vazio não muda nada e com null é recusado"() {
        given: "uma tarefa gravada"
        def id = tarefaService.criar(corpo()).id

        expect: "o corpo vazio é aceito"
        tarefaService.alterar(id, [:]).name == 'Curso'

        when: "um campo obrigatório vai nulo"
        tarefaService.alterar(id, [name: null, category: null])

        then: "os dois campos são apontados"
        def erro = thrown(TarefaInvalidaException)
        erro.erros == [name: 'nullable', category: 'nullable']
    }

    def "id inexistente é recusado em todas as operações"() {
        when: "a operação usa um id que não existe"
        operacao(tarefaService)

        then: "a tarefa não é encontrada"
        thrown(TarefaNaoEncontradaException)

        where:
        operacao << [
                { it.buscar(-1L) }, { it.substituir(-1L, [:]) }, { it.alterar(-1L, [:]) }, { it.excluir(-1L) }
        ]
    }
}
