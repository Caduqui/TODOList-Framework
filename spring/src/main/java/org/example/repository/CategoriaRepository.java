package org.example.repository;

import org.example.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * @author Guilherme Lima Conte
 */

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findByChave(String chave);

    List<Categoria> findAllByOrderByChave();
}
