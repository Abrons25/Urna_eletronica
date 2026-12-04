/*
 * Arquivo: Candidato.java
 * Descricao: Classe que representa um candidato participante da eleicao.
 */
package model;

/**
 * Armazena os dados eleitorais e a contagem de votos de um candidato.
 */
public class Candidato extends Pessoa {

    private int numero;
    private String partido;
    private String cargo;
    private int votos;

    public Candidato(String nome, int numero, String partido, String cargo) {
        super(nome);
        this.numero = numero;
        this.partido = partido;
        this.cargo = cargo;
        this.votos = 0;
    }

    public int getNumero() {
        return numero;
    }

    public String getPartido() {
        return partido;
    }

    public String getCargo() {
        return cargo;
    }

    public int getVotos() {
        return votos;
    }

    public void adicionarVoto() {
        this.votos++;
    }
}