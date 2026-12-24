package org.example.exception;

import java.util.Map;

/**
 * @author Guilherme Lima Conte
 */

public class TarefaInvalidaException extends DadosInvalidosException {
    public TarefaInvalidaException(Map<String, String> erros) {
        super("Tarefa inválida", erros);
    }
}
