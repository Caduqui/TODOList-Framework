package org.example.service;

import org.example.exception.ConsultaInvalidaException;
import org.example.model.Categoria;
import org.example.model.StatusTarefa;
import org.example.model.Tarefa;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Filtros e ordenação da listagem, lidos dos parâmetros da URL.
 *
 * @author Guilherme Lima Conte
 */

public class ConsultaTarefas {
    private static final Map<String, String> DIRECAO_PADRAO = Map.of("priority", "desc", "date", "asc", "name", "asc");

    private final Map<String, String> erros = new LinkedHashMap<>();
    private final Specification<Tarefa> filtro;
    private final Sort ordenacao;

    public ConsultaTarefas(Map<String, List<String>> parametros) {
        Optional<String> categoria = ler(parametros, "categoria", valor -> true);
        Optional<String> prioridade = ler(parametros, "prioridade", valor -> valor.matches("[1-5]"));
        Optional<String> status = ler(parametros, "status", ConsultaTarefas::ehStatus);
        String ordenarPor = ler(parametros, "ordenarPor", DIRECAO_PADRAO::containsKey).orElse("priority");
        String direcao = ler(parametros, "direcao", List.of("asc", "desc")::contains)
                .orElse(DIRECAO_PADRAO.get(ordenarPor));

        if (!erros.isEmpty()) {
            throw new ConsultaInvalidaException(erros);
        }

        List<Specification<Tarefa>> filtros = new ArrayList<>();
        categoria.map(Categoria::chaveDe).ifPresent(chave -> filtros.add(
                (tarefa, consulta, criterio) -> criterio.equal(tarefa.get("category").get("chave"), chave)));
        prioridade.map(Integer::valueOf).ifPresent(valor -> filtros.add(
                (tarefa, consulta, criterio) -> criterio.equal(tarefa.get("priority"), valor)));
        status.map(StatusTarefa::valueOf).ifPresent(valor -> filtros.add(
                (tarefa, consulta, criterio) -> criterio.equal(tarefa.get("status"), valor)));

        this.filtro = Specification.allOf(filtros);
        this.ordenacao = Sort.by(new Sort.Order(Sort.Direction.fromString(direcao), ordenarPor), Sort.Order.asc("id"));
    }

    public Specification<Tarefa> getFiltro() {
        return filtro;
    }

    public Sort getOrdenacao() {
        return ordenacao;
    }

    private Optional<String> ler(Map<String, List<String>> parametros, String nome, Predicate<String> aceita) {
        List<String> valores = parametros.getOrDefault(nome, List.of());
        if (valores.isEmpty()) {
            return Optional.empty();
        }
        if (valores.size() > 1 || !aceita.test(valores.get(0))) {
            erros.put(nome, "invalido");
            return Optional.empty();
        }
        return Optional.of(valores.get(0));
    }

    private static boolean ehStatus(String valor) {
        return Arrays.stream(StatusTarefa.values()).anyMatch(status -> status.name().equals(valor));
    }
}
