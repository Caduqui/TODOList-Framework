package org.example

/**
 * @author Guilherme Lima Conte
 */
class TarefaInvalidaException extends DadosInvalidosException {
    TarefaInvalidaException(Map<String, String> erros) {
        super('Tarefa inválida', erros)
    }
}
