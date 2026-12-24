package org.example

import org.example.model.Categoria
import org.example.model.StatusTarefa
import org.example.model.Tarefa
import org.example.repository.CategoriaRepository
import org.example.repository.TarefaRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import spock.lang.Specification

import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Aplicação completa com o relógio parado em AGORA. Os testes gravam de verdade no H2.
 *
 * @author Guilherme Lima Conte
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(RelogioParado)
abstract class IntegracaoSpec extends Specification {
    static final LocalDateTime AGORA = LocalDateTime.of(2030, 1, 10, 12, 0, 30)

    @Autowired
    TarefaRepository tarefaRepository
    @Autowired
    CategoriaRepository categoriaRepository

    def cleanup() {
        tarefaRepository.deleteAll()
        categoriaRepository.deleteAll()
    }

    static Map<String, Object> corpo(Map<String, Object> alteracoes = [:]) {
        [name: 'Certificado', description: 'Entregar', date: '2030-01-20T18:00', priority: 3, category: 'Estudos'] + alteracoes
    }

    Tarefa gravada(Map<String, Object> alteracoes = [:]) {
        def nomeCategoria = alteracoes.category ?: 'Estudos'
        def categoria = categoriaRepository.findByChave(Categoria.chaveDe(nomeCategoria))
                .orElseGet { categoriaRepository.save(new Categoria(nomeCategoria)) }
        def campos = [name: 'Certificado', description: 'Entregar', date: LocalDateTime.of(2030, 1, 20, 18, 0),
                      priority: 3, status: StatusTarefa.BACKLOG] + alteracoes + [category: categoria]
        tarefaRepository.save(new Tarefa(campos))
    }

    @TestConfiguration
    static class RelogioParado {
        @Bean
        @Primary
        Clock relogioParado() {
            def fuso = ZoneId.systemDefault()
            Clock.fixed(AGORA.atZone(fuso).toInstant(), fuso)
        }
    }
}
