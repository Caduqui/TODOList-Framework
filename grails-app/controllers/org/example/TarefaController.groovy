package org.example

import org.springframework.context.MessageSource

/**
 * @author Guilherme Lima Conte
 */
class TarefaController {
    TarefaService tarefaService
    MessageSource messageSource

    def listar() {
        render view: 'listar', model: [tarefas: tarefaService.listar(new ConsultaTarefas(params))]
    }

    def buscar() {
        render view: 'exibir', model: [tarefa: tarefaService.buscar(params.long('id'))]
    }

    def tratarConsultaInvalida(ConsultaInvalidaException excecao) {
        responderErro(400, excecao.message, detalhar('consulta', excecao.erros))
    }

    def tratarNaoEncontrada(TarefaNaoEncontradaException excecao) {
        responderErro(404, excecao.message)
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
