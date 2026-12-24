package org.example.service;

import org.example.model.Categoria;
import org.example.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Guilherme Lima Conte
 */

@Service
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepository.findAllByOrderByChave();
    }

    @Transactional
    public Categoria buscarOuCadastrar(String nome) {
        return categoriaRepository.findByChave(Categoria.chaveDe(nome))
                .orElseGet(() -> categoriaRepository.save(new Categoria(nome)));
    }
}
