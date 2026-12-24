package org.example

import java.time.Clock
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * @author Guilherme Lima Conte
 */
class Tarefa {
    static final int PRIORIDADE_MINIMA = 1
    static final int PRIORIDADE_MAXIMA = 5

    String name
    String description
    LocalDateTime date
    Integer priority
    Categoria category
    StatusTarefa status = StatusTarefa.BACKLOG

    Clock relogio = Clock.systemDefaultZone()

    static transients = ['relogio']

    static constraints = {
        name validator: { it == null || !it.isBlank() ?: 'emBranco' }
        description validator: { it == null || !it.isBlank() ?: 'emBranco' }
        date validator: { LocalDateTime data, Tarefa tarefa ->
            data == null || !tarefa.dataNoPassado(data) ?: 'noPassado'
        }
        priority validator: { it == null || it in PRIORIDADE_MINIMA..PRIORIDADE_MAXIMA ?: 'foraDaFaixa' }
    }

    static mapping = {
        id generator: 'identity'
        name sqlType: 'varchar'
        description sqlType: 'varchar'
        date column: 'data_termino'
        category fetch: 'join'
    }

    // Uma tarefa já vencida pode ser editada ou concluída sem adiar o término.
    private boolean dataNoPassado(LocalDateTime data) {
        boolean dataMudou = id == null || isDirty('date')
        dataMudou && data < LocalDateTime.now(relogio).truncatedTo(ChronoUnit.MINUTES)
    }
}
