package org.example.dto;

import org.example.model.Categoria;

/**
 * @author Guilherme Lima Conte
 */

public record CategoriaResposta(Long id, String nome) {
    public static CategoriaResposta de(Categoria categoria) {
        return new CategoriaResposta(categoria.getId(), categoria.getNome());
    }
}
