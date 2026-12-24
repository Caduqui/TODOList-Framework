package org.example

/**
 * @author Guilherme Lima Conte
 */
class Categoria {
    String nome
    // Nome em minúsculas: a unicidade no banco também precisa ignorar a caixa.
    String chave

    void setNome(String nome) {
        this.nome = nome
        this.chave = chaveDe(nome)
    }

    static String chaveDe(String nome) {
        nome?.toLowerCase(Locale.ROOT)
    }

    static constraints = {
        nome validator: { it == null || !it.isBlank() ?: 'emBranco' }
        chave unique: true
    }

    static mapping = {
        id generator: 'identity'
        version false
        nome sqlType: 'varchar'
        chave sqlType: 'varchar'
    }
}
