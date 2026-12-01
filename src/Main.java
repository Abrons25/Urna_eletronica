public class Main {
    public static void main(String[] args) {
        Urna urna = new Urna();


        urna.cadastrarCandidato(new Candidato("Nirton Afonso", 12, "Partido Da Computaçao"));
        urna.cadastrarCandidato(new Candidato("Taijara", 45, "Partido dos Dados"));
        urna.cadastrarCandidato(new Candidato("Vanessa Nascimento", 77, "Partido da Fisica"));
        urna.cadastrarCandidato(new Candidato("Jaison Santos", 51, "Partido Heineken"));
        urna.cadastrarCandidato(new Candidato("Lucas Ferreira", 26, "Partido do Magnetismo"));


        urna.cadastrarEleitor(new Eleitor("João Silva", "777"));
        urna.cadastrarEleitor(new Eleitor("Maria Souza", "999"));
        urna.cadastrarEleitor(new Eleitor("Carlos Oliveira", "333"));
        urna.cadastrarEleitor(new Eleitor("Marcelo", "666"));

        JanelaUrna janela = new JanelaUrna(urna);
        janela.setVisible(true);
    }
}