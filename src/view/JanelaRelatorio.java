/*
 * Arquivo: JanelaRelatorio.java
 * Descricao: Janela grafica dedicada a exibicao dos relatorios inicial e final da eleicao.
 */
package view;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Exibe o relatorio formatado separado por cargo com percentuais e contagem de votos.
 */
public class JanelaRelatorio extends JFrame {

    private JTextArea areaTexto;
    private JButton botaoFechar;

    public JanelaRelatorio(String tituloJanela, String conteudoRelatorio) {
        setTitle(tituloJanela);
        setSize(520, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        areaTexto = new JTextArea(conteudoRelatorio);
        areaTexto.setEditable(false);
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaTexto.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane painelRolagem = new JScrollPane(areaTexto);
        add(painelRolagem, BorderLayout.CENTER);

        JPanel painelRodape = new JPanel();
        botaoFechar = new JButton("Fechar Relatorio");
        botaoFechar.addActionListener(evento -> dispose());
        painelRodape.add(botaoFechar);
        add(painelRodape, BorderLayout.SOUTH);
    }
}