package org.example

/**
 * @author Guilherme Lima Conte
 */
class UrlMappings {
    static mappings = {
        get "/tarefas"(controller: 'tarefa', action: 'listar')
        post "/tarefas"(controller: 'tarefa', action: 'criar')
        "/tarefas/$id"(controller: 'tarefa') {
            action = [GET: 'buscar', PUT: 'substituir', PATCH: 'alterar', DELETE: 'excluir']
            constraints { id matches: /\d+/ }
        }
        get "/categorias"(controller: 'categoria', action: 'listar')

        "500"(view: '/error')
        "404"(view: '/notFound')
    }
}
