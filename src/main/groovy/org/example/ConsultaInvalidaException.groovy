package org.example

/**
 * @author Guilherme Lima Conte
 */
class ConsultaInvalidaException extends DadosInvalidosException {
    ConsultaInvalidaException(Map<String, String> erros) {
        super('Consulta inválida', erros)
    }
}
