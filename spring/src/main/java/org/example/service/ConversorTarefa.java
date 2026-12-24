package org.example.service;

import org.example.model.StatusTarefa;
import org.example.model.Tarefa;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Converte o corpo JSON de uma tarefa para os tipos do modelo, separando o que não pôde ser aceito.
 *
 * @author Guilherme Lima Conte
 */

public class ConversorTarefa {
    public static final List<String> CAMPOS = List.of("name", "description", "date", "priority", "category", "status");

    // STRICT recusa datas que não existem, como 30 de fevereiro, em vez de ajustá-las.
    // O ano tem largura fixa porque "uuuu" aceitaria mais de quatro dígitos com sinal.
    public static final DateTimeFormatter FORMATO_DATA = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4)
            .appendPattern("-MM-dd'T'HH:mm")
            .toFormatter()
            .withResolverStyle(ResolverStyle.STRICT);

    private final Map<String, Object> valores = new HashMap<>();
    private final Map<String, String> erros = new HashMap<>();

    public ConversorTarefa(Map<String, Object> corpo) {
        CAMPOS.stream().filter(corpo::containsKey).forEach(campo -> converter(campo, corpo.get(campo)));
    }

    public Map<String, String> getErros() {
        return Map.copyOf(erros);
    }

    public <T> Optional<T> valor(String campo, Class<T> tipo) {
        return Optional.ofNullable(tipo.cast(valores.get(campo)));
    }

    private void converter(String campo, Object valor) {
        if (valor == null) {
            erros.put(campo, "nullable");
            return;
        }

        switch (campo) {
            case "date" -> converterData(valor);
            case "priority" -> converterPrioridade(valor);
            case "status" -> converterStatus(valor);
            default -> converterTexto(campo, valor);
        }
    }

    private void converterTexto(String campo, Object valor) {
        if (!(valor instanceof String texto)) {
            erros.put(campo, "tipoInvalido");
        } else if (texto.isBlank()) {
            erros.put(campo, "emBranco");
        } else {
            valores.put(campo, texto);
        }
    }

    private void converterData(Object valor) {
        try {
            valores.put("date", LocalDateTime.parse(valor.toString(), FORMATO_DATA));
        } catch (DateTimeParseException excecao) {
            erros.put("date", "tipoInvalido");
        }
    }

    private void converterPrioridade(Object valor) {
        boolean inteiroGrande = valor instanceof Long || valor instanceof BigInteger;
        if (!inteiroGrande && !(valor instanceof Integer)) {
            erros.put("priority", "tipoInvalido");
        } else if (inteiroGrande || foraDaFaixa((Integer) valor)) {
            erros.put("priority", "foraDaFaixa");
        } else {
            valores.put("priority", valor);
        }
    }

    private static boolean foraDaFaixa(int prioridade) {
        return prioridade < Tarefa.PRIORIDADE_MINIMA || prioridade > Tarefa.PRIORIDADE_MAXIMA;
    }

    private void converterStatus(Object valor) {
        try {
            valores.put("status", StatusTarefa.valueOf(valor.toString()));
        } catch (IllegalArgumentException excecao) {
            erros.put("status", "tipoInvalido");
        }
    }
}
