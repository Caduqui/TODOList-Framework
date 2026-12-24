package org.example.repository;

import org.example.model.Tarefa;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

/**
 * @author Guilherme Lima Conte
 */

public interface TarefaRepository extends JpaRepository<Tarefa, Long>, JpaSpecificationExecutor<Tarefa> {
    @Override
    @EntityGraph(attributePaths = "category")
    Optional<Tarefa> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "category")
    List<Tarefa> findAll(Specification<Tarefa> filtro, Sort ordenacao);
}
