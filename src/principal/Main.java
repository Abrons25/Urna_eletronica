/*
 * Arquivo: Main.java
 * Descricao: Ponto de entrada da aplicacao que inicializa dados, controlador e interface.
 */
package principal;

import controller.UrnaControlador;
import model.BancoFirebase;
import model.Candidato;
import model.Eleitor;
import model.Urna;
import view.JanelaUrna;

/**
 * Inicializa a urna eletronica com candidatos e eleitores padrao.
 */
public class Main {

    public static void main(String[] args) {
        String urlFirebase = "https://urna-java-default-rtdb.firebaseio.com/";
        BancoFirebase bancoFirebase = new BancoFirebase(urlFirebase);
        Urna urna = new Urna(bancoFirebase);

        // Candidatos a Governador
        urna.cadastrarCandidato(new Candidato("Carlos Mendes", 10, "Partido da Educacao", Urna.CARGO_GOVERNADOR));
        urna.cadastrarCandidato(new Candidato("Fernanda Lima", 20, "Partido da Saude", Urna.CARGO_GOVERNADOR));
        urna.cadastrarCandidato(new Candidato("Roberto Alves", 30, "Partido da Inovacao", Urna.CARGO_GOVERNADOR));

        // Candidatos a Presidente
        urna.cadastrarCandidato(new Candidato("Nirton Afonso", 12, "Partido A", Urna.CARGO_PRESIDENTE));
        urna.cadastrarCandidato(new Candidato("Taijara", 45, "Partido B", Urna.CARGO_PRESIDENTE));
        urna.cadastrarCandidato(new Candidato("Vanessa Nascimento", 77, "Partido C", Urna.CARGO_PRESIDENTE));
        urna.cadastrarCandidato(new Candidato("Jaison Santos", 51, "Partido D", Urna.CARGO_PRESIDENTE));
        urna.cadastrarCandidato(new Candidato("Lucas Ferreira", 26, "Partido E", Urna.CARGO_PRESIDENTE));

        // Eleitores iniciais
        urna.cadastrarEleitor(new Eleitor("Joao Silva", "111"));
        urna.cadastrarEleitor(new Eleitor("Maria Souza", "222"));
        urna.cadastrarEleitor(new Eleitor("Carlos Oliveira", "333"));

        UrnaControlador controlador = new UrnaControlador(urna);
        JanelaUrna janela = new JanelaUrna(controlador);
        janela.setVisible(true);
    }
}