package org.example

/**
 * @author Guilherme Lima Conte
 */
class UrlMappings {
    static mappings = {
        get "/tarefas"(controller: 'tarefa', action: 'listar')
        get "/tarefas/$id"(controller: 'tarefa', action: 'buscar') {
            constraints { id matches: /\d+/ }
        }
        get "/categorias"(controller: 'categoria', action: 'listar')

        "500"(view: '/error')
        "404"(view: '/notFound')
    }
}
