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
        urna.cadastrarCandidato(new Candidato("Marcos Vinicius", 10, "Partido da analise", Urna.CARGO_GOVERNADOR));
        urna.cadastrarCandidato(new Candidato("Caio Eduardo", 20, "Partido da Coodenado", Urna.CARGO_GOVERNADOR));
        urna.cadastrarCandidato(new Candidato("Osvaldo Andrade", 30, "Partido da Inovacao", Urna.CARGO_GOVERNADOR));

        // Candidatos a Presidente
        urna.cadastrarCandidato(new Candidato("Nirton Afonso", 12, "Partido da Computaçao", Urna.CARGO_PRESIDENTE));
        urna.cadastrarCandidato(new Candidato("Taijara", 45, "Partido dos dados", Urna.CARGO_PRESIDENTE));
        urna.cadastrarCandidato(new Candidato("Vanessa Nascimento", 77, "Partido do Calculo", Urna.CARGO_PRESIDENTE));
        urna.cadastrarCandidato(new Candidato("Jaison Santos", 51, "Partido Heiniken", Urna.CARGO_PRESIDENTE));
        urna.cadastrarCandidato(new Candidato("Lucas Ferreira", 26, "Partido da Fisica", Urna.CARGO_PRESIDENTE));

        // Eleitores iniciais
        urna.cadastrarEleitor(new Eleitor("Guilherme Lima", "111"));
        urna.cadastrarEleitor(new Eleitor("Gabriel Carvalho", "222"));
        urna.cadastrarEleitor(new Eleitor("Abraao Sued", "333"));

        UrnaControlador controlador = new UrnaControlador(urna);
        JanelaUrna janela = new JanelaUrna(controlador);
        janela.setVisible(true);
    }
}