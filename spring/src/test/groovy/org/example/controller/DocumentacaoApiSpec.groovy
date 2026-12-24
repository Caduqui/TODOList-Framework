package org.example.controller

/**
 * @author Guilherme Lima Conte
 */
class DocumentacaoApiSpec extends ApiSpec {
    def "o contrato publicado descreve cada endpoint com os seus códigos"() {
        when: "o contrato é pedido"
        def contrato = ler(chamar('GET', '/v3/api-docs'))

        then: "ele tem os sete endpoints, com os códigos da spec"
        contrato.paths.collectEntries { rota, metodos ->
            [rota, metodos.collectEntries { metodo, operacao -> [metodo, operacao.responses.keySet().sort()] }]
        } == [
                '/tarefas'     : [get: ['200', '400'], post: ['201', '400', '415', '422']],
                '/tarefas/{id}': [get: ['200', '404'], put: ['200', '400', '404', '415', '422'],
                                  patch: ['200', '400', '404', '415', '422'], delete: ['204', '404']],
                '/categorias'  : [get: ['200']]
        ]

        and: "todos têm resumo"
        contrato.paths.values().every { metodos -> metodos.values().every { it.summary } }
    }

    def "o contrato descreve os parâmetros da listagem e os corpos"() {
        when: "o contrato é pedido"
        def contrato = ler(chamar('GET', '/v3/api-docs'))
        def esquemaDe = { operacao -> operacao.requestBody.content['application/json'].schema['$ref'].tokenize('/').last() }
        def esquemas = contrato.components.schemas

        then: "os filtros e a ordenação aparecem, sem o mapa que os recebe"
        contrato.paths['/tarefas'].get.parameters*.name == ['categoria', 'prioridade', 'status', 'ordenarPor', 'direcao']

        and: "criar exige os campos obrigatórios, substituir também o status, e alterar nenhum"
        def obrigatorios = ['name', 'description', 'date', 'priority', 'category']
        esquemas[esquemaDe(contrato.paths['/tarefas'].post)].required as Set == obrigatorios as Set
        esquemas[esquemaDe(contrato.paths['/tarefas/{id}'].put)].required as Set == (obrigatorios + 'status') as Set
        !esquemas[esquemaDe(contrato.paths['/tarefas/{id}'].patch)].required
    }

    def "a tela do Swagger abre"() {
        expect: "o endereço curto redireciona para a tela"
        chamar('GET', '/swagger-ui.html').statusCode() == 302
        chamar('GET', '/swagger-ui/index.html').statusCode() == 200
    }
}
