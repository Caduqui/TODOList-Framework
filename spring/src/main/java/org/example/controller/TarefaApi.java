package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.dto.ErroResposta;
import org.example.dto.TarefaAlteracao;
import org.example.dto.TarefaCriacao;
import org.example.dto.TarefaResposta;
import org.example.dto.TarefaSubstituicao;
import org.example.model.StatusTarefa;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;

import java.util.List;
import java.util.Map;

/**
 * Documentação dos endpoints de tarefa no Swagger, separada do controller para não encobrir o código dele.
 *
 * @author Guilherme Lima Conte
 */

@Tag(name = "Tarefas")
public interface TarefaApi {
    @Operation(summary = "Lista as tarefas, com filtros e ordenação",
            description = "Os filtros podem ser combinados. Empates na ordenação são resolvidos pelo id crescente.")
    @Parameter(name = "categoria", in = ParameterIn.QUERY, description = "Nome da categoria, sem diferenciar maiúsculas",
            schema = @Schema(type = "string"))
    @Parameter(name = "prioridade", in = ParameterIn.QUERY, description = "Prioridade de 1 a 5",
            schema = @Schema(type = "integer", minimum = "1", maximum = "5"))
    @Parameter(name = "status", in = ParameterIn.QUERY, description = "Situação da tarefa",
            schema = @Schema(implementation = StatusTarefa.class))
    @Parameter(name = "ordenarPor", in = ParameterIn.QUERY, description = "Campo da ordenação",
            schema = @Schema(type = "string", allowableValues = {"priority", "date", "name"}, defaultValue = "priority"))
    @Parameter(name = "direcao", in = ParameterIn.QUERY,
            description = "Sem ela, priority usa desc, e date e name usam asc",
            schema = @Schema(type = "string", allowableValues = {"asc", "desc"}))
    @ApiResponse(responseCode = "200", description = "Tarefas encontradas; a lista pode ser vazia")
    @ApiResponse(responseCode = "400", description = "Parâmetro de consulta inválido",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    List<TarefaResposta> listar(@Parameter(hidden = true) MultiValueMap<String, String> parametros);

    @Operation(summary = "Busca uma tarefa")
    @ApiResponse(responseCode = "200", description = "Tarefa encontrada")
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    TarefaResposta buscar(Long id);

    @Operation(summary = "Cria uma tarefa")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = TarefaCriacao.class)))
    @ApiResponse(responseCode = "201", description = "Tarefa criada; o cabeçalho Location traz o endereço dela")
    @ApiResponse(responseCode = "400", description = "O corpo não é um objeto JSON válido",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    @ApiResponse(responseCode = "415", description = "O corpo não é application/json",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    @ApiResponse(responseCode = "422", description = "Um ou mais campos violam uma regra",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    ResponseEntity<TarefaResposta> criar(Map<String, Object> corpo);

    @Operation(summary = "Substitui todos os campos de uma tarefa")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = TarefaSubstituicao.class)))
    @ApiResponse(responseCode = "200", description = "Tarefa substituída")
    @ApiResponse(responseCode = "400", description = "O corpo não é um objeto JSON válido",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    @ApiResponse(responseCode = "415", description = "O corpo não é application/json",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    @ApiResponse(responseCode = "422", description = "Um ou mais campos violam uma regra",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    TarefaResposta substituir(Long id, Map<String, Object> corpo);

    @Operation(summary = "Altera só os campos enviados", description = "Para concluir uma tarefa, envie o status DONE.")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = TarefaAlteracao.class)))
    @ApiResponse(responseCode = "200", description = "Tarefa alterada")
    @ApiResponse(responseCode = "400", description = "O corpo não é um objeto JSON válido",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    @ApiResponse(responseCode = "415", description = "O corpo não é application/json",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    @ApiResponse(responseCode = "422", description = "Um ou mais campos violam uma regra",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    TarefaResposta alterar(Long id, Map<String, Object> corpo);

    @Operation(summary = "Exclui uma tarefa")
    @ApiResponse(responseCode = "204", description = "Tarefa excluída")
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada",
            content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    void excluir(Long id);
}
