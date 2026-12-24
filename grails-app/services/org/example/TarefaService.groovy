package org.example

import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

import java.time.Clock

/**
 * @author Guilherme Lima Conte
 */
class TarefaService {
    CategoriaService categoriaService
    Clock relogio

    @ReadOnly
    List<Tarefa> listar(ConsultaTarefas consulta) {
        Tarefa.createCriteria().list {
            if (consulta.categoria != null) {
                category { eq 'chave', Categoria.chaveDe(consulta.categoria) }
            }
            if (consulta.prioridade != null) {
                eq 'priority', consulta.prioridade
            }
            if (consulta.status != null) {
                eq 'status', consulta.status
            }
            order consulta.ordenarPor, consulta.direcao
            order 'id', 'asc'
        } as List<Tarefa>
    }

    @ReadOnly
    Tarefa buscar(Long id) {
        encontrar(id)
    }

    @Transactional
    Tarefa criar(Map<String, Object> corpo) {
        def comStatus = corpo.status == null ? corpo + [status: StatusTarefa.BACKLOG.name()] : corpo
        gravar(new Tarefa(), comStatus)
    }

    @Transactional
    Tarefa substituir(Long id, Map<String, Object> corpo) {
        def todosOsCampos = ConversorTarefa.CAMPOS.collectEntries { [it, corpo[it]] }
        gravar(encontrar(id), todosOsCampos)
    }

    @Transactional
    Tarefa alterar(Long id, Map<String, Object> corpo) {
        gravar(encontrar(id), corpo)
    }

    @Transactional
    void excluir(Long id) {
        encontrar(id).delete()
    }

    private static Tarefa encontrar(Long id) {
        def tarefa = Tarefa.get(id)
        if (!tarefa) {
            throw new TarefaNaoEncontradaException()
        }
        tarefa
    }

    // A exceção desfaz a transação, incluindo a categoria cadastrada no caminho.
    private Tarefa gravar(Tarefa tarefa, Map<String, Object> corpo) {
        def conversor = new ConversorTarefa(corpo)
        def valores = conversor.valores
        // Antes de alterar a tarefa: a busca da categoria faz o Hibernate gravar o que estiver pendente.
        if (valores.category != null) {
            valores.category = categoriaService.buscarOuCadastrar(valores.category as String)
        }

        tarefa.relogio = relogio
        valores.each { campo, valor -> tarefa[campo] = valor }
        tarefa.validate()

        def errosDoDominio = tarefa.errors.fieldErrors.collectEntries { [it.field, it.code] }
        def erros = errosDoDominio + conversor.erros
        if (erros) {
            throw new TarefaInvalidaException(ConversorTarefa.CAMPOS.findAll { it in erros }.collectEntries { [it, erros[it]] })
        }
        tarefa.save(validate: false)
    }
}
