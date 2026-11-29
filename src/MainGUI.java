import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entrada da versão gráfica. O Main.java do colega (menu no console) continua
 * intacto; aqui só montamos a mesma Urna e abrimos a janela.
 */
public class MainGUI {
    public static void main(String[] args) {
        Urna urna = new UrnaComBuscaPorNome(); // permite liberar o eleitor pelo nome ou pelo título

        urna.cadastrarCandidato(new Candidato("Nirton Afonso", 12, "Partido dos Algoritmos (PA)"));
        urna.cadastrarCandidato(new Candidato("Taijara", 45, "Partido Petrobras (PP)"));
        urna.cadastrarCandidato(new Candidato("Vanessa Nascimento", 77, "Partido de Fisica (PF)"));
        urna.cadastrarCandidato(new Candidato("Jaison Santos", 51, "Partido Heineken (PH)"));
        urna.cadastrarCandidato(new Candidato("Lucas Ferreira", 66, "Partido dos Circuitos Eletricos (PCE)"));

        urna.cadastrarEleitor(new Eleitor("João Silva", "111"));
        urna.cadastrarEleitor(new Eleitor("Maria Souza", "222"));
        urna.cadastrarEleitor(new Eleitor("Carlos Oliveira", "333"));

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // segue com o visual padrão do Swing
            }
            new JanelaUrna(urna).setVisible(true);
        });
    }
}