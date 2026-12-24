package org.example.controller;

import org.example.dto.CategoriaResposta;
import org.example.service.CategoriaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Guilherme Lima Conte
 */

@RestController
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<CategoriaResposta> listar() {
        return categoriaService.listar().stream().map(CategoriaResposta::de).toList();
    }
}
