package org.example

import grails.testing.mixin.integration.Integration
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Autowired
import spock.lang.Specification

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * Base dos testes que chamam a API por HTTP.
 *
 * @author Guilherme Lima Conte
 */
@Integration
abstract class ApiSpec extends Specification {
    static final LocalDateTime AMANHA = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MINUTES)

    private static final HttpClient CLIENTE = HttpClient.newHttpClient()

    @Autowired
    TarefaService tarefaService

    void cleanup() {
        LimpezaBanco.limpar()
    }

    protected static Map corpo(Map valores = [:]) {
        [name: 'Curso', description: 'Certificado', date: AMANHA.toString(), priority: 3, category: 'Estudos'] + valores
    }

    protected HttpResponse<String> chamar(String metodo, String caminho, Object corpo = null) {
        def texto = corpo instanceof CharSequence ? corpo.toString() : JsonOutput.toJson(corpo)
        def publicador = corpo == null ?
                HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(texto)
        def requisicao = HttpRequest.newBuilder(URI.create("http://localhost:$serverPort$caminho"))
                .header('Content-Type', 'application/json')
                .method(metodo, publicador)
                .build()
        CLIENTE.send(requisicao, HttpResponse.BodyHandlers.ofString())
    }

    protected static Object json(HttpResponse<String> resposta) {
        new JsonSlurper().parseText(resposta.body())
    }
}
