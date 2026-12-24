package org.example.dto;

import java.util.List;

/**
 * @author Guilherme Lima Conte
 */

public record ErroResposta(String mensagem, List<ErroCampo> erros) {
    public record ErroCampo(String campo, String mensagem) {
    }

    public static ErroResposta semCampos(String mensagem) {
        return new ErroResposta(mensagem, List.of());
    }
}
