package org.example.repository

import org.example.model.Categoria
import org.example.model.StatusTarefa
import org.example.model.Tarefa
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager
import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */
@DataJpaTest
class TarefaRepositorySpec extends Specification {
    @Autowired
    TarefaRepository repositorio
    @Autowired
    TestEntityManager banco

    def "grava a tarefa e a lê de volta com a categoria"() {
        given: "uma tarefa com descrição longa"
        def descricao = 'x' * 1000
        def tarefa = new Tarefa(
                name: 'Certificado', description: descricao, date: LocalDateTime.of(2030, 12, 29, 18, 0),
                priority: 5, category: banco.persist(new Categoria('Estudos'))
        )

        when: "a tarefa é gravada e lida do banco, sem o cache da sessão"
        def id = repositorio.saveAndFlush(tarefa).id
        banco.clear()
        def lida = repositorio.findById(id).get()

        then: "os campos são os mesmos e o status inicial é BACKLOG"
        with(lida) {
            name == 'Certificado'
            description == descricao
            date == LocalDateTime.of(2030, 12, 29, 18, 0)
            priority == 5
            category.nome == 'Estudos'
            status == StatusTarefa.BACKLOG
        }
    }
}
