package org.example

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */
class LimpezaBanco {
    static void limpar() {
        Tarefa.withNewTransaction {
            Tarefa.executeUpdate('delete Tarefa', [:])
            Categoria.executeUpdate('delete Categoria', [:])
        }
    }

    // Grava direto no banco: a API não deixa criar uma tarefa já vencida.
    static void vencer(Long id) {
        Tarefa.withNewTransaction {
            Tarefa.executeUpdate('update Tarefa set date = :data where id = :id',
                    [data: LocalDateTime.of(2020, 1, 1, 8, 0), id: id])
        }
    }
}
