package org.example

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

/**
 * Converte o corpo JSON de uma tarefa para os tipos do domínio, separando o que não pôde ser convertido.
 *
 * @author Guilherme Lima Conte
 */
class ConversorTarefa {
    static final List<String> CAMPOS = ['name', 'description', 'date', 'priority', 'category', 'status'].asImmutable()

    // STRICT recusa datas que não existem, como 30 de fevereiro, em vez de ajustá-las.
    static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm").withResolverStyle(ResolverStyle.STRICT)

    final Map<String, Object> valores = [:]
    final Map<String, String> erros = [:]

    ConversorTarefa(Map<String, Object> corpo) {
        CAMPOS.findAll { corpo.containsKey(it) }.each { converter(it, corpo[it]) }
    }

    private void converter(String campo, Object valor) {
        if (valor == null) {
            valores[campo] = null
            return
        }

        switch (campo) {
            case 'date': converterData(valor); break
            case 'priority': converterPrioridade(valor); break
            case 'status': converterStatus(valor); break
            default: converterTexto(campo, valor)
        }
    }

    private void converterTexto(String campo, Object valor) {
        if (!(valor instanceof String)) {
            erros[campo] = 'tipoInvalido'
        } else if (valor.isBlank()) {
            erros[campo] = 'emBranco'
        } else {
            valores[campo] = valor
        }
    }

    private void converterData(Object valor) {
        try {
            valores.date = LocalDateTime.parse(valor as String, FORMATO_DATA)
        } catch (DateTimeParseException ignored) {
            erros.date = 'tipoInvalido'
        }
    }

    private void converterPrioridade(Object valor) {
        if (valor instanceof Integer) {
            valores.priority = valor
        } else {
            erros.priority = valor instanceof Long || valor instanceof BigInteger ? 'foraDaFaixa' : 'tipoInvalido'
        }
    }

    private void converterStatus(Object valor) {
        def status = StatusTarefa.values().find { it.name() == valor }
        if (status) {
            valores.status = status
        } else {
            erros.status = 'tipoInvalido'
        }
    }
}
