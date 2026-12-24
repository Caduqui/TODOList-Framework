package org.example.controller;

import org.example.dto.TarefaResposta;
import org.example.service.ConsultaTarefas;
import org.example.service.TarefaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * @author Guilherme Lima Conte
 */

@RestController
@RequestMapping("/tarefas")
public class TarefaController implements TarefaApi {
    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @Override
    @GetMapping
    public List<TarefaResposta> listar(@RequestParam MultiValueMap<String, String> parametros) {
        return tarefaService.listar(new ConsultaTarefas(parametros)).stream().map(TarefaResposta::de).toList();
    }

    @Override
    @GetMapping("/{id}")
    public TarefaResposta buscar(@PathVariable Long id) {
        return TarefaResposta.de(tarefaService.buscar(id));
    }

    @Override
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TarefaResposta> criar(@RequestBody Map<String, Object> corpo) {
        TarefaResposta tarefa = TarefaResposta.de(tarefaService.criar(corpo));
        URI endereco = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(tarefa.id())
                .toUri();
        return ResponseEntity.created(endereco).body(tarefa);
    }

    @Override
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public TarefaResposta substituir(@PathVariable Long id, @RequestBody Map<String, Object> corpo) {
        return TarefaResposta.de(tarefaService.substituir(id, corpo));
    }

    @Override
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public TarefaResposta alterar(@PathVariable Long id, @RequestBody Map<String, Object> corpo) {
        return TarefaResposta.de(tarefaService.alterar(id, corpo));
    }

    @Override
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        tarefaService.excluir(id);
    }
}
