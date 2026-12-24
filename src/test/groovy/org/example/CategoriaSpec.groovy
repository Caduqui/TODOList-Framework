package org.example

import grails.testing.gorm.DomainUnitTest
import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */
class CategoriaSpec extends Specification implements DomainUnitTest<Categoria> {
    def "a chave ignora maiúsculas e o nome é mantido"() {
        when: "uma categoria recebe o nome"
        def categoria = new Categoria(nome: 'Educação FÍSICA')

        then: "só a chave é normalizada"
        categoria.nome == 'Educação FÍSICA'
        categoria.chave == 'educação física'
    }

    def "o nome '#nome' é recusado"() {
        expect: "a categoria é inválida"
        !new Categoria(nome: nome).validate()

        where:
        nome << [null, '', '   ']
    }

    def "categoria com o mesmo nome em outra caixa é recusada"() {
        given: "uma categoria gravada"
        new Categoria(nome: 'Estudos').save(flush: true, failOnError: true)

        expect: "a repetida não é válida"
        !new Categoria(nome: 'ESTUDOS').validate()
    }
}
