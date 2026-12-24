package org.example.controller;

import org.example.dto.TarefaResposta;
import org.example.service.ConsultaTarefas;
import org.example.service.TarefaService;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Guilherme Lima Conte
 */

@RestController
@RequestMapping("/tarefas")
public class TarefaController {
    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    public List<TarefaResposta> listar(@RequestParam MultiValueMap<String, String> parametros) {
        return tarefaService.listar(new ConsultaTarefas(parametros)).stream().map(TarefaResposta::de).toList();
    }

    @GetMapping("/{id}")
    public TarefaResposta buscar(@PathVariable Long id) {
        return TarefaResposta.de(tarefaService.buscar(id));
    }
}
