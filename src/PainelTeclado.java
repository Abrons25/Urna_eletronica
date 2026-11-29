import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Teclado da urna (lado direito). É "burro" de propósito: não conhece a Urna
 * nem o controlador, apenas avisa quem implementar a interface Acoes.
 */
public class PainelTeclado extends JPanel {

    /** Quem quiser reagir ao teclado implementa esta interface (a JanelaUrna). */
    public interface Acoes {
        void digito(int numero);
        void branco();
        void corrige();
        void confirma();
    }

    private static final Color TECLA_PRETA = new Color(0x2B2B2B);
    private static final Color BRANCO = Color.WHITE;
    private static final Color LARANJA = new Color(0xF28C28);
    private static final Color VERDE = new Color(0x2E9E4F);

    public PainelTeclado(Acoes acoes) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setPreferredSize(new Dimension(300, 440));

        JPanel numeros = new JPanel(new GridLayout(4, 3, 8, 8));
        numeros.setOpaque(false);
        for (int n = 1; n <= 9; n++) {
            numeros.add(criarDigito(n, acoes));
        }
        numeros.add(espaco());
        numeros.add(criarDigito(0, acoes));
        numeros.add(espaco());

        JPanel funcoes = new JPanel(new GridLayout(1, 3, 8, 8));
        funcoes.setOpaque(false);
        funcoes.setPreferredSize(new Dimension(300, 70));

        Tecla branco = new Tecla("BRANCO", BRANCO, Color.BLACK, 12);
        branco.addActionListener(e -> acoes.branco());
        Tecla corrige = new Tecla("CORRIGE", LARANJA, Color.BLACK, 12);
        corrige.addActionListener(e -> acoes.corrige());
        Tecla confirma = new Tecla("CONFIRMA", VERDE, Color.BLACK, 12);
        confirma.addActionListener(e -> acoes.confirma());
        funcoes.add(branco);
        funcoes.add(corrige);
        funcoes.add(confirma);

        add(numeros, BorderLayout.CENTER);
        add(funcoes, BorderLayout.SOUTH);
    }

    private JPanel espaco() {
        JPanel vazio = new JPanel();
        vazio.setOpaque(false);
        return vazio;
    }

    private Tecla criarDigito(int n, Acoes acoes) {
        Tecla t = new Tecla(String.valueOf(n), TECLA_PRETA, Color.WHITE, 26);
        t.addActionListener(e -> acoes.digito(n));
        return t;
    }

    /** Botão que se desenha sozinho, para ter a mesma aparência em qualquer sistema. */
    private static class Tecla extends JButton {
        private final Color fundo;
        private final Color cor;

        Tecla(String rotulo, Color fundo, Color cor, int tamanhoFonte) {
            super(rotulo);
            this.fundo = fundo;
            this.cor = cor;
            setFont(new Font("SansSerif", Font.BOLD, tamanhoFonte));
            setFocusable(false); // o foco fica na janela, para os atalhos do teclado físico
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g.setColor(getModel().isPressed() ? fundo.darker() : fundo);
            g.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g.setColor(new Color(0, 0, 0, 90));
            g.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(cor);
            g.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    (h + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }
}
