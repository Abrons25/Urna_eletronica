import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * "Visor" da urna. Só DESENHA: pergunta ao ControladorVotacao o que mostrar
 * e ao AvatarProvider qual imagem usar. Não altera nenhum estado.
 */
public class PainelTela extends JPanel {

    private static final String CARGO = "PRESIDENTE";
    private static final Color TEXTO = new Color(0x111111);
    private static final Color TEXTO_SUAVE = new Color(0x555555);
    private static final String FAMILIA = "SansSerif";

    private static final int MARGEM = 30;
    private static final int FOTO_L = 180;
    private static final int FOTO_A = 240;
    private static final int FOTO_Y = 60;

    private final ControladorVotacao controlador;
    private final AvatarProvider avatares;
    private boolean fim;

    public PainelTela(ControladorVotacao controlador, AvatarProvider avatares) {
        this.controlador = controlador;
        this.avatares = avatares;
        setPreferredSize(new Dimension(620, 440));
        setBackground(new Color(0xF4F4F0));
        setBorder(BorderFactory.createLineBorder(new Color(0x303030), 4));
    }

    public void setFim(boolean fim) {
        this.fim = fim;
        repaint();
    }

    public void atualizar() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        if (fim) {
            desenharFim(g);
        } else if (controlador.getEleitorAtual() != null) {
            desenharVotacao(g);
        }
        g.dispose();
    }

    // ------------------------------------------------------------ telas

    private void desenharFim(Graphics2D g) {
        g.setColor(TEXTO);
        g.setFont(new Font(FAMILIA, Font.BOLD, 140));
        centralizar(g, "FIM", 0, getHeight() / 2 + 40, getWidth());
        g.setFont(new Font(FAMILIA, Font.BOLD, 26));
        String votou = "VOTOU";
        g.drawString(votou, getWidth() - MARGEM - g.getFontMetrics().stringWidth(votou), getHeight() - 36);
    }

    private void desenharVotacao(Graphics2D g) {
        int w = getWidth();
        int h = getHeight();
        ControladorVotacao.Previa previa = controlador.getPrevia();

        // cabeçalho
        g.setColor(TEXTO);
        g.setFont(new Font(FAMILIA, Font.PLAIN, 14));
        g.drawString("SEU VOTO PARA", MARGEM, 40);
        g.setFont(new Font(FAMILIA, Font.BOLD, 34));
        g.drawString(CARGO, MARGEM, 80);

        g.setColor(TEXTO_SUAVE);
        g.setFont(new Font(FAMILIA, Font.PLAIN, 12));
        String eleitor = "Eleitor: " + controlador.getEleitorAtual().getNome();
        g.drawString(eleitor, w - MARGEM - g.getFontMetrics().stringWidth(eleitor), 30);

        int fotoX = w - MARGEM - FOTO_L;

        if (previa == ControladorVotacao.Previa.BRANCO) {
            g.setColor(TEXTO);
            g.setFont(new Font(FAMILIA, Font.BOLD, 44));
            centralizar(g, "VOTO EM BRANCO", 0, h / 2 + 10, w);
        } else {
            desenharCaixasDeDigitos(g);
            int larguraTexto = fotoX - MARGEM - 24;

            if (previa == ControladorVotacao.Previa.CANDIDATO) {
                Candidato c = controlador.getCandidatoAtual();
                desenharCampo(g, "Nome:", c.getNome(), 215, larguraTexto);
                desenharCampo(g, "Partido:", c.getPartido(), 270, larguraTexto);
                Image avatar = avatares.obterAvatar(c);
                desenharImagemAjustada(g, avatar, fotoX, FOTO_Y, FOTO_L, FOTO_A);
                g.setColor(TEXTO_SUAVE);
                g.setFont(new Font(FAMILIA, Font.PLAIN, 12));
                centralizar(g, CARGO, fotoX, FOTO_Y + FOTO_A + 20, FOTO_L);
            } else if (previa == ControladorVotacao.Previa.NULO) {
                g.setColor(TEXTO);
                g.setFont(new Font(FAMILIA, Font.BOLD, 20));
                g.drawString("NÚMERO ERRADO", MARGEM, 225);
                g.setColor(new Color(0xB00020));
                g.setFont(new Font(FAMILIA, Font.BOLD, 40));
                g.drawString("VOTO NULO", MARGEM, 275);
                desenharIconeNulo(g, fotoX, FOTO_Y, FOTO_L, FOTO_A);
            }
        }

        if (controlador.podeConfirmar()) {
            g.setColor(TEXTO);
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine(MARGEM, h - 96, w - MARGEM, h - 96);
            g.setFont(new Font(FAMILIA, Font.PLAIN, 13));
            g.drawString("Aperte a tecla:", MARGEM, h - 74);
            g.drawString("VERDE para CONFIRMAR este voto", MARGEM + 40, h - 54);
            g.drawString("LARANJA para REINICIAR este voto", MARGEM + 40, h - 34);
        }
    }

    // ------------------------------------------------------------ pedaços

    private void desenharCaixasDeDigitos(Graphics2D g) {
        int y = 110;
        String digitos = controlador.getDigitos();
        g.setColor(TEXTO);
        g.setFont(new Font(FAMILIA, Font.PLAIN, 18));
        g.drawString("Número:", MARGEM, y + 36);
        for (int i = 0; i < ControladorVotacao.DIGITOS; i++) {
            int bx = MARGEM + 90 + i * 54;
            g.setColor(Color.WHITE);
            g.fillRect(bx, y, 46, 54);
            g.setColor(TEXTO);
            g.setStroke(new BasicStroke(2f));
            g.drawRect(bx, y, 46, 54);
            if (i < digitos.length()) {
                g.setFont(new Font(FAMILIA, Font.BOLD, 36));
                centralizar(g, String.valueOf(digitos.charAt(i)), bx, y + 41, 46);
            }
        }
    }

    private void desenharCampo(Graphics2D g, String rotulo, String valor, int y, int larguraMax) {
        g.setColor(TEXTO_SUAVE);
        g.setFont(new Font(FAMILIA, Font.PLAIN, 14));
        g.drawString(rotulo, MARGEM, y);
        g.setColor(TEXTO);
        g.setFont(fonteQueCabe(g, valor, larguraMax, 26));
        g.drawString(valor, MARGEM, y + 28);
    }

    private void desenharIconeNulo(Graphics2D g, int x, int y, int l, int a) {
        g.setColor(new Color(0xE2E2DE));
        g.fillRect(x, y, l, a);
        g.setColor(TEXTO_SUAVE);
        g.setStroke(new BasicStroke(2f));
        g.drawRect(x, y, l, a);
        g.setFont(new Font(FAMILIA, Font.BOLD, 140));
        centralizar(g, "?", x, y + a / 2 + 50, l);
    }

    /** Desenha a imagem dentro da caixa mantendo a proporção. */
    private void desenharImagemAjustada(Graphics2D g, Image img, int x, int y, int l, int a) {
        int iw = img.getWidth(null);
        int ih = img.getHeight(null);
        double escala = Math.min((double) l / iw, (double) a / ih);
        int dw = (int) (iw * escala);
        int dh = (int) (ih * escala);
        int dx = x + (l - dw) / 2;
        int dy = y + (a - dh) / 2;
        g.drawImage(img, dx, dy, dw, dh, null);
        g.setColor(TEXTO);
        g.setStroke(new BasicStroke(2f));
        g.drawRect(dx, dy, dw, dh);
    }

    private Font fonteQueCabe(Graphics2D g, String texto, int larguraMax, int tamanhoInicial) {
        for (int tam = tamanhoInicial; tam > 10; tam--) {
            Font f = new Font(FAMILIA, Font.BOLD, tam);
            if (g.getFontMetrics(f).stringWidth(texto) <= larguraMax) {
                return f;
            }
        }
        return new Font(FAMILIA, Font.BOLD, 10);
    }

    private void centralizar(Graphics2D g, String texto, int x, int baseline, int largura) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texto, x + (largura - fm.stringWidth(texto)) / 2, baseline);
    }
}
