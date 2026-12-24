package org.example

/**
 * @author Guilherme Lima Conte
 */
class TarefaNaoEncontradaException extends RuntimeException {
    TarefaNaoEncontradaException() {
        super('Tarefa não encontrada')
    }
}
