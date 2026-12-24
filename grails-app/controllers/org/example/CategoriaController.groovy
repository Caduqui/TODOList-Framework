package org.example

/**
 * @author Guilherme Lima Conte
 */
class CategoriaController {
    CategoriaService categoriaService

    def listar() {
        render view: 'listar', model: [categorias: categoriaService.listar()]
    }
}
