package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.dto.CategoriaResposta;
import org.example.service.CategoriaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Guilherme Lima Conte
 */

@Tag(name = "Categorias")
@RestController
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @Operation(summary = "Lista as categorias cadastradas, em ordem alfabética")
    @GetMapping
    public List<CategoriaResposta> listar() {
        return categoriaService.listar().stream().map(CategoriaResposta::de).toList();
    }
}
