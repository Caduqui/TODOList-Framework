package org.example.exception;

/**
 * @author Guilherme Lima Conte
 */

public class TarefaNaoEncontradaException extends RuntimeException {
    public TarefaNaoEncontradaException() {
        super("Tarefa não encontrada");
    }
}
