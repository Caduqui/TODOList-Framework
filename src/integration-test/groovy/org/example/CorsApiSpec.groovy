package org.example

import grails.testing.mixin.integration.Integration
import spock.lang.Unroll

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

/**
 * @author Guilherme Lima Conte
 */
@Integration
class CorsApiSpec extends ApiSpec {
    private static final String FRONTEND = 'http://localhost:4200'
    private static final String OUTRA = 'http://outra.example'

    @Unroll
    void "a consulta prévia de #metodo #rota é aceita para o front-end"() {
        when: 'o navegador pergunta se pode fazer a chamada'
        def resposta = chamarDe(FRONTEND, 'OPTIONS', rota, metodo)

        then: 'a origem e o verbo são liberados'
        resposta.statusCode() == 200
        origemLiberada(resposta) == FRONTEND
        resposta.headers().firstValue('Access-Control-Allow-Methods').get().contains(metodo)

        where:
        metodo   | rota
        'GET'    | '/categorias'
        'POST'   | '/tarefas'
        'PUT'    | '/tarefas/1'
        'PATCH'  | '/tarefas/1'
        'DELETE' | '/tarefas/1'
    }

    @Unroll
    void "GET #rota do front-end recebe #status com a origem liberada"() {
        when: 'o front-end chama a API'
        def resposta = chamarDe(FRONTEND, 'GET', rota)

        then: 'a resposta pode ser lida pelo navegador, também quando é um erro'
        resposta.statusCode() == status
        origemLiberada(resposta) == FRONTEND

        where:
        rota           || status
        '/tarefas'     || 200
        '/categorias'  || 200
        '/tarefas/999' || 404
    }

    void "outra origem é recusada"() {
        when: 'uma página de outro endereço chama a API'
        def previa = chamarDe(OUTRA, 'OPTIONS', '/tarefas/1', 'PATCH')
        def comum = chamarDe(OUTRA, 'GET', '/tarefas')

        then: 'nenhuma das chamadas é liberada'
        [previa, comum]*.statusCode() == [403, 403]
        [previa, comum].every { origemLiberada(it) == null }
    }

    private HttpResponse<String> chamarDe(String origem, String verbo, String rota, String metodoPedido = null) {
        def requisicao = HttpRequest.newBuilder(URI.create("http://localhost:$serverPort$rota"))
                .method(verbo, HttpRequest.BodyPublishers.noBody())
                .header('Origin', origem)
        if (metodoPedido) {
            requisicao.header('Access-Control-Request-Method', metodoPedido)
                    .header('Access-Control-Request-Headers', 'content-type')
        }
        HttpClient.newHttpClient().send(requisicao.build(), HttpResponse.BodyHandlers.ofString())
    }

    private static String origemLiberada(HttpResponse<String> resposta) {
        resposta.headers().firstValue('Access-Control-Allow-Origin').orElse(null)
    }
}
