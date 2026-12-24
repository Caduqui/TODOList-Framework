package org.example

/**
 * Filtros e ordenação da listagem, lidos dos parâmetros da URL.
 *
 * @author Guilherme Lima Conte
 */
class ConsultaTarefas {
    private static final Map<String, String> DIRECAO_PADRAO = [priority: 'desc', date: 'asc', name: 'asc'].asImmutable()

    final String categoria
    final Integer prioridade
    final StatusTarefa status
    final String ordenarPor
    final String direcao

    ConsultaTarefas(Map parametros) {
        def erros = [:]
        def ler = { String nome, Closure<Boolean> aceita ->
            def valor = parametros[nome]
            if (valor == null) {
                return null
            }
            // Parâmetro repetido na URL chega como array.
            if (valor instanceof CharSequence && aceita(valor.toString())) {
                return valor.toString()
            }
            erros[nome] = 'invalido'
            null
        }

        categoria = ler('categoria') { true }
        prioridade = ler('prioridade') { it ==~ /[1-5]/ }?.toInteger()
        status = ler('status') { String valor -> StatusTarefa.values()*.name().contains(valor) } as StatusTarefa
        ordenarPor = ler('ordenarPor') { DIRECAO_PADRAO.containsKey(it) } ?: 'priority'
        direcao = ler('direcao') { it in ['asc', 'desc'] } ?: DIRECAO_PADRAO[ordenarPor]

        if (erros) {
            throw new ConsultaInvalidaException(erros)
        }
    }
}
