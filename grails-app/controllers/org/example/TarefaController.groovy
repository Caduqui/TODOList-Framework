package org.example

import grails.web.mapping.LinkGenerator
import groovy.json.JsonException
import groovy.json.JsonSlurper
import org.springframework.context.MessageSource

/**
 * @author Guilherme Lima Conte
 */
class TarefaController {
    TarefaService tarefaService
    MessageSource messageSource
    LinkGenerator grailsLinkGenerator

    def listar() {
        render view: 'listar', model: [tarefas: tarefaService.listar(new ConsultaTarefas(params))]
    }

    def buscar() {
        render view: 'exibir', model: [tarefa: tarefaService.buscar(params.long('id'))]
    }

    def criar() {
        def tarefa = tarefaService.criar(lerCorpo())
        response.status = 201
        response.setHeader('Location', grailsLinkGenerator.link(uri: "/tarefas/$tarefa.id", absolute: true))
        render view: 'exibir', model: [tarefa: tarefa]
    }

    def substituir() {
        render view: 'exibir', model: [tarefa: tarefaService.substituir(params.long('id'), lerCorpo())]
    }

    def alterar() {
        render view: 'exibir', model: [tarefa: tarefaService.alterar(params.long('id'), lerCorpo())]
    }

    def excluir() {
        tarefaService.excluir(params.long('id'))
        render status: 204
    }

    def tratarCorpoInvalido(CorpoInvalidoException excecao) {
        responderErro(400, excecao.message)
    }

    def tratarTarefaInvalida(TarefaInvalidaException excecao) {
        responderErro(422, excecao.message, detalhar('tarefa', excecao.erros))
    }

    def tratarConsultaInvalida(ConsultaInvalidaException excecao) {
        responderErro(400, excecao.message, detalhar('consulta', excecao.erros))
    }

    def tratarNaoEncontrada(TarefaNaoEncontradaException excecao) {
        responderErro(404, excecao.message)
    }

    // Sem o binding do Grails, que aplica trim e converte valores de outro tipo em silêncio.
    private Map<String, Object> lerCorpo() {
        def corpo = null
        try {
            corpo = new JsonSlurper().parseText(request.inputStream.getText('UTF-8'))
        } catch (JsonException | IllegalArgumentException ignored) {
            // Tratado abaixo, junto com o JSON válido que não é um objeto.
        }
        if (!(corpo instanceof Map)) {
            throw new CorpoInvalidoException()
        }
        corpo
    }

    private List<Map> detalhar(String prefixo, Map<String, String> erros) {
        erros.collect { campo, codigo ->
            [campo: campo, mensagem: messageSource.getMessage("${prefixo}.${campo}.${codigo}", null, request.locale)]
        }
    }

    private void responderErro(int status, String mensagem, List<Map> erros = []) {
        response.status = status
        render view: '/erro', model: [mensagem: mensagem, erros: erros]
    }
}
