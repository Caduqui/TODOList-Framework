package org.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Locale;

/**
 * @author Guilherme Lima Conte
 */

@Entity
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "varchar")
    private String nome;

    // Nome em minúsculas: a unicidade no banco também precisa ignorar a caixa.
    @Column(nullable = false, unique = true, columnDefinition = "varchar")
    private String chave;

    protected Categoria() {
    }

    public Categoria(String nome) {
        this.nome = nome;
        this.chave = chaveDe(nome);
    }

    public static String chaveDe(String nome) {
        return nome.toLowerCase(Locale.ROOT);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getChave() {
        return chave;
    }
}
