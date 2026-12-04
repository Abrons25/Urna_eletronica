/*
 * Arquivo: Pessoa.java
 * Descricao: Classe abstrata base que representa uma pessoa no sistema eleitoral.
 */
package model;

/**
 * Representa os dados comuns entre candidatos e eleitores.
 */
public abstract class Pessoa {

    private String nome;

    public Pessoa(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}