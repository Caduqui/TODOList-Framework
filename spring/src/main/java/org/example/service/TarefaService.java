package org.example.service;

import org.example.exception.TarefaInvalidaException;
import org.example.exception.TarefaNaoEncontradaException;
import org.example.model.StatusTarefa;
import org.example.model.Tarefa;
import org.example.repository.TarefaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Guilherme Lima Conte
 */

@Service
public class TarefaService {
    private final TarefaRepository tarefaRepository;
    private final CategoriaService categoriaService;
    private final Clock relogio;

    public TarefaService(TarefaRepository tarefaRepository, CategoriaService categoriaService, Clock relogio) {
        this.tarefaRepository = tarefaRepository;
        this.categoriaService = categoriaService;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public List<Tarefa> listar(ConsultaTarefas consulta) {
        return tarefaRepository.findAll(consulta.getFiltro(), consulta.getOrdenacao());
    }

    @Transactional(readOnly = true)
    public Tarefa buscar(Long id) {
        return tarefaRepository.findById(id).orElseThrow(TarefaNaoEncontradaException::new);
    }

    @Transactional
    public Tarefa criar(Map<String, Object> corpo) {
        Map<String, Object> campos = comTodosOsCampos(corpo);
        campos.putIfAbsent("status", StatusTarefa.BACKLOG.name());
        return gravar(new Tarefa(), campos);
    }

    @Transactional
    public Tarefa substituir(Long id, Map<String, Object> corpo) {
        return gravar(buscar(id), comTodosOsCampos(corpo));
    }

    @Transactional
    public Tarefa alterar(Long id, Map<String, Object> corpo) {
        return gravar(buscar(id), corpo);
    }

    @Transactional
    public void excluir(Long id) {
        tarefaRepository.delete(buscar(id));
    }

    // Campo ausente vira nulo, para ser cobrado como obrigatório.
    private static Map<String, Object> comTodosOsCampos(Map<String, Object> corpo) {
        Map<String, Object> campos = new HashMap<>();
        ConversorTarefa.CAMPOS.forEach(campo -> campos.put(campo, corpo.get(campo)));
        return campos;
    }

    private Tarefa gravar(Tarefa tarefa, Map<String, Object> corpo) {
        ConversorTarefa conversor = new ConversorTarefa(corpo);
        validar(tarefa, conversor);

        conversor.valor("name", String.class).ifPresent(tarefa::setName);
        conversor.valor("description", String.class).ifPresent(tarefa::setDescription);
        conversor.valor("date", LocalDateTime.class).ifPresent(tarefa::setDate);
        conversor.valor("priority", Integer.class).ifPresent(tarefa::setPriority);
        conversor.valor("status", StatusTarefa.class).ifPresent(tarefa::setStatus);
        conversor.valor("category", String.class)
                .map(categoriaService::buscarOuCadastrar)
                .ifPresent(tarefa::setCategory);
        return tarefaRepository.save(tarefa);
    }

    private void validar(Tarefa tarefa, ConversorTarefa conversor) {
        Map<String, String> erros = new HashMap<>(conversor.getErros());
        conversor.valor("date", LocalDateTime.class)
                .filter(data -> mudouParaOPassado(tarefa, data))
                .ifPresent(data -> erros.put("date", "noPassado"));

        if (!erros.isEmpty()) {
            Map<String, String> naOrdemDosCampos = new LinkedHashMap<>();
            ConversorTarefa.CAMPOS.stream()
                    .filter(erros::containsKey)
                    .forEach(campo -> naOrdemDosCampos.put(campo, erros.get(campo)));
            throw new TarefaInvalidaException(naOrdemDosCampos);
        }
    }

    // Uma tarefa já vencida pode ser editada ou concluída sem adiar o término.
    private boolean mudouParaOPassado(Tarefa tarefa, LocalDateTime data) {
        boolean dataMudou = !data.equals(tarefa.getDate());
        return dataMudou && data.isBefore(LocalDateTime.now(relogio).truncatedTo(ChronoUnit.MINUTES));
    }
}
