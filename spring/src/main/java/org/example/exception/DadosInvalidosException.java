package org.example.exception;

import java.util.Map;

/**
 * @author Guilherme Lima Conte
 */

public abstract class DadosInvalidosException extends RuntimeException {
    private final Map<String, String> erros;

    protected DadosInvalidosException(String mensagem, Map<String, String> erros) {
        super(mensagem);
        this.erros = erros;
    }

    public Map<String, String> getErros() {
        return erros;
    }
}
