package org.example.exception;

import java.util.Map;

/**
 * @author Guilherme Lima Conte
 */

public class ConsultaInvalidaException extends DadosInvalidosException {
    public ConsultaInvalidaException(Map<String, String> erros) {
        super("Consulta inválida", erros);
    }
}
