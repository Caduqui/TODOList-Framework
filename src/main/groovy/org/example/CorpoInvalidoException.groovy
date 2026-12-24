package org.example

/**
 * @author Guilherme Lima Conte
 */
class CorpoInvalidoException extends RuntimeException {
    CorpoInvalidoException() {
        super('O corpo da requisição deve ser um objeto JSON válido')
    }
}
