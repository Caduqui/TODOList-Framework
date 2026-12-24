package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.example.model.StatusTarefa;

/**
 * Só descreve o corpo no Swagger: a leitura é feita por ConversorTarefa.
 *
 * @author Guilherme Lima Conte
 */

@Schema(description = "Só os campos que devem mudar")
public record TarefaAlteracao(
        @Schema(description = "Nome da tarefa", example = "Certificado de curso")
        String name,
        @Schema(description = "Descrição da tarefa", example = "Entregar o certificado")
        String description,
        @Schema(description = "Término, em aaaa-mm-ddThh:mm. Se mudar, não pode ser anterior ao momento atual",
                example = "2030-12-29T18:00")
        String date,
        @Schema(description = "Prioridade de 1 a 5, sendo 5 a mais alta", example = "5")
        Integer priority,
        @Schema(description = "Categoria. É cadastrada se não existir, sem diferenciar maiúsculas", example = "Estudos")
        String category,
        @Schema(description = "Situação da tarefa", example = "TODO")
        StatusTarefa status
) {
}
