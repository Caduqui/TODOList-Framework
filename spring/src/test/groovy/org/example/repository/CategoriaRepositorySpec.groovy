package org.example.repository

import org.example.model.Categoria
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.dao.DataIntegrityViolationException
import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */
@DataJpaTest
class CategoriaRepositorySpec extends Specification {
    @Autowired
    CategoriaRepository repositorio

    def "encontra a categoria pela chave, sem diferenciar maiúsculas"() {
        given: "uma categoria cadastrada"
        repositorio.saveAndFlush(new Categoria('Estudos'))

        expect: "a busca com outra caixa devolve o nome cadastrado"
        repositorio.findByChave(Categoria.chaveDe('ESTUDOS')).get().nome == 'Estudos'
        repositorio.findByChave(Categoria.chaveDe('Casa')).empty
    }

    def "o banco recusa a mesma categoria com outra caixa"() {
        given: "uma categoria cadastrada"
        repositorio.saveAndFlush(new Categoria('Estudos'))

        when: "o mesmo nome é gravado em maiúsculas"
        repositorio.saveAndFlush(new Categoria('ESTUDOS'))

        then: "a unicidade é violada"
        thrown(DataIntegrityViolationException)
    }

    def "lista as categorias em ordem alfabética, sem diferenciar maiúsculas"() {
        given: "categorias fora de ordem"
        ['trabalho', 'Casa', 'estudos'].each { repositorio.save(new Categoria(it)) }

        expect: "a ordem é alfabética"
        repositorio.findAllByOrderByChave()*.nome == ['Casa', 'estudos', 'trabalho']
    }
}
