package org.example

import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

/**
 * @author Guilherme Lima Conte
 */
class CategoriaService {
    @ReadOnly
    List<Categoria> listar() {
        Categoria.list(sort: 'chave')
    }

    @Transactional
    Categoria buscarOuCadastrar(String nome) {
        Categoria.findByChave(Categoria.chaveDe(nome)) ?: cadastrar(nome)
    }

    private static Categoria cadastrar(String nome) {
        def categoria = new Categoria()
        categoria.nome = nome
        categoria.save(failOnError: true)
    }
}
