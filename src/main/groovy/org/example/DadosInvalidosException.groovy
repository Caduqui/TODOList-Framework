package org.example

/**
 * @author Guilherme Lima Conte
 */
abstract class DadosInvalidosException extends RuntimeException {
    /** Código da mensagem de cada campo recusado. */
    final Map<String, String> erros

    protected DadosInvalidosException(String mensagem, Map<String, String> erros) {
        super(mensagem)
        this.erros = erros
    }
}
