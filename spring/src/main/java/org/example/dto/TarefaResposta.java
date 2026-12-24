package org.example.dto;

import org.example.model.StatusTarefa;
import org.example.model.Tarefa;
import org.example.service.ConversorTarefa;

/**
 * @author Guilherme Lima Conte
 */

public record TarefaResposta(
        Long id,
        String name,
        String description,
        String date,
        Integer priority,
        String category,
        StatusTarefa status
) {
    public static TarefaResposta de(Tarefa tarefa) {
        return new TarefaResposta(
                tarefa.getId(),
                tarefa.getName(),
                tarefa.getDescription(),
                ConversorTarefa.FORMATO_DATA.format(tarefa.getDate()),
                tarefa.getPriority(),
                tarefa.getCategory().getNome(),
                tarefa.getStatus()
        );
    }
}
