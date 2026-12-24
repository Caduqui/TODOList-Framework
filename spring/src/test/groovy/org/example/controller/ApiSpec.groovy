package org.example.controller

import org.example.IntegracaoSpec
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import tools.jackson.databind.json.JsonMapper

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

/**
 * Chama a API por HTTP, na porta aleatória em que ela subiu.
 *
 * @author Guilherme Lima Conte
 */
abstract class ApiSpec extends IntegracaoSpec {
    @LocalServerPort
    int porta
    @Autowired
    JsonMapper json

    HttpResponse<String> chamar(String metodo, String rota, Object corpo = null, String tipo = 'application/json') {
        def texto = corpo == null || corpo instanceof String ? corpo : json.writeValueAsString(corpo)
        def requisicao = HttpRequest.newBuilder(URI.create("http://localhost:$porta$rota"))
                .method(metodo, texto == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(texto))
        if (texto != null) {
            requisicao.header('Content-Type', tipo)
        }
        HttpClient.newHttpClient().send(requisicao.build(), HttpResponse.BodyHandlers.ofString())
    }

    Object ler(HttpResponse<String> resposta) {
        json.readValue(resposta.body(), Object)
    }

    Map<String, String> errosPorCampo(HttpResponse<String> resposta) {
        ler(resposta).erros.collectEntries { [it.campo, it.mensagem] }
    }
}
