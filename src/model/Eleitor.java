/*
 * Arquivo: Eleitor.java
 * Descricao: Classe que representa um eleitor cadastrado na urna.
 */
package model;

/**
 * Armazena o titulo e o controle de votacao de cada eleitor.
 */
public class Eleitor extends Pessoa {

    private String titulo;
    private boolean jaVotou;

    public Eleitor(String nome, String titulo) {
        super(nome);
        this.titulo = titulo;
        this.jaVotou = false;
    }

    public String getTitulo() {
        return titulo;
    }

    public boolean isJaVotou() {
        return jaVotou;
    }

    public void registrarVoto() {
        this.jaVotou = true;
    }
}