import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Desenha um "bonequinho feio" aleatório (formato de cabeça, cabelo, olhos,
 * nariz, boca, óculos, bigode...) usando apenas Java2D, sem arquivos externos.
 *
 * Cada chamada gera um boneco DIFERENTE. Quem garante que o candidato
 * mantenha o mesmo rosto é o SeletorImagemCandidato (cache).
 */
public class GeradorBonecoFeio implements AvatarProvider {

    public static final int LARGURA = 240;
    public static final int ALTURA = 320;

    private static final Color[] PELES = {
        new Color(0xFFDBAC), new Color(0xF1C27D), new Color(0xE0AC69),
        new Color(0xC68642), new Color(0x8D5524), new Color(0xB5D99C), new Color(0xE8A0A0)
    };
    private static final Color[] CABELOS = {
        new Color(0x1B1B1B), new Color(0x5A3825), new Color(0xE6C35C),
        new Color(0xB8431F), new Color(0xBDBDBD), new Color(0x3A6FD8), new Color(0x8E44AD)
    };
    private static final Color[] ROUPAS = {
        new Color(0x2C3E50), new Color(0x7F1D1D), new Color(0x1E6B3A),
        new Color(0x555555), new Color(0xC0392B), new Color(0x2471A3)
    };
    private static final Color CONTORNO = new Color(0, 0, 0, 170);
    private static final Color VERMELHO_ESCURO = new Color(0x7A1F1F);
    private static final Stroke TRACO = new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

    @Override
    public Image obterAvatar(Candidato candidato) {
        return gerar(new Random());
    }

    public BufferedImage gerar(Random r) {
        BufferedImage img = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(TRACO);

        Color pele = sortear(r, PELES);
        Color cabelo = sortear(r, CABELOS);

        // fundo
        g.setColor(Color.getHSBColor(r.nextFloat(), 0.25f + r.nextFloat() * 0.25f, 0.95f));
        g.fillRect(0, 0, LARGURA, ALTURA);

        // medidas da cabeça
        int cx = LARGURA / 2;
        int cy = 150;
        int w = 110 + r.nextInt(60);
        int h = 130 + r.nextInt(50);
        int x = cx - w / 2;
        int y = cy - h / 2;

        desenharCorpo(g, r, cx, pele);

        int estilo = r.nextInt(6);
        if (estilo == 2) { // cabelo black power: fica ATRÁS da cabeça
            Shape afro = new Ellipse2D.Double(x - 25, y - 25, w + 50, h * 0.8 + 20);
            preencher(g, afro, cabelo);
        }

        desenharOrelhas(g, r, x, w, cy, pele);
        preencher(g, sortearCabeca(r, x, y, w, h), pele);
        desenharCabelo(g, r, estilo, cabelo, x, y, w, h, cx, cy);

        // olhos
        int olhoY = y + (int) (h * 0.40);
        int afast = (int) (w * (0.20 + r.nextDouble() * 0.10));
        int tamE = 16 + r.nextInt(18);
        int tamD = 16 + r.nextInt(18);
        desenharOlho(g, r, cx - afast, olhoY, tamE);
        desenharOlho(g, r, cx + afast, olhoY + r.nextInt(7) - 3, tamD);
        desenharSobrancelhas(g, r, cabelo.darker(), cx, afast, olhoY, tamE, tamD);

        int narizY = y + (int) (h * 0.55);
        desenharNariz(g, r, pele, cx, narizY);
        desenharBoca(g, r, cx, y + (int) (h * 0.76));

        // acessórios aleatórios
        if (r.nextInt(3) == 0) { // óculos
            int ro = Math.max(tamE, tamD) + 12;
            g.setColor(new Color(0x222222));
            g.setStroke(new BasicStroke(3f));
            g.draw(new Ellipse2D.Double(cx - afast - ro / 2.0, olhoY - ro / 2.0, ro, ro));
            g.draw(new Ellipse2D.Double(cx + afast - ro / 2.0, olhoY - ro / 2.0, ro, ro));
            g.drawLine(cx - afast + ro / 2, olhoY, cx + afast - ro / 2, olhoY);
        }
        if (r.nextInt(3) == 0) { // bigode
            g.setColor(cabelo);
            g.fill(new Ellipse2D.Double(cx - 36, narizY + 14, 36, 14));
            g.fill(new Ellipse2D.Double(cx, narizY + 14, 36, 14));
        }
        if (r.nextInt(3) == 0) { // verruga
            int vx = cx + (r.nextBoolean() ? 1 : -1) * (int) (w * 0.28);
            g.setColor(new Color(0x5A3A2A));
            g.fillOval(vx, narizY + 6, 9, 9);
        }

        g.dispose();
        return img;
    }

    // ------------------------------------------------------------ partes

    private void desenharCorpo(Graphics2D g, Random r, int cx, Color pele) {
        g.setColor(pele.darker());
        g.fillRect(cx - 24, 200, 48, 50); // pescoço

        Shape terno = new RoundRectangle2D.Double(cx - 95, 240, 190, 140, 70, 70);
        preencher(g, terno, sortear(r, ROUPAS));

        g.setColor(Color.WHITE); // colarinho em V
        g.fillPolygon(new int[] {cx - 32, cx + 32, cx}, new int[] {240, 240, 292}, 3);
        if (r.nextBoolean()) { // gravata
            g.setColor(sortear(r, ROUPAS).brighter());
            g.fillPolygon(new int[] {cx - 8, cx + 8, cx + 5, cx - 5}, new int[] {252, 252, 310, 310}, 4);
        }
    }

    private void desenharOrelhas(Graphics2D g, Random r, int x, int w, int cy, Color pele) {
        int a = 18 + r.nextInt(22);
        int b = Math.max(12, a + r.nextInt(14) - 7); // orelhas desiguais
        int ey = cy - 15 + r.nextInt(15);
        preencher(g, new Ellipse2D.Double(x - a / 2.0, ey, a, a * 1.4), pele);
        preencher(g, new Ellipse2D.Double(x + w - b / 2.0, ey, b, b * 1.4), pele);
    }

    private Shape sortearCabeca(Random r, int x, int y, int w, int h) {
        switch (r.nextInt(4)) {
            case 0:
                return new Ellipse2D.Double(x, y, w, h);
            case 1:
                return new RoundRectangle2D.Double(x, y, w, h, 50, 50);
            case 2: { // pera: topo estreito, queixo largo
                Area a = new Area(new Ellipse2D.Double(x + w * 0.12, y, w * 0.76, h * 0.65));
                a.add(new Area(new Ellipse2D.Double(x, y + h * 0.3, w, h * 0.7)));
                return a;
            }
            default: { // batata: topo largo, queixo estreito
                Area a = new Area(new Ellipse2D.Double(x, y, w, h * 0.7));
                a.add(new Area(new Ellipse2D.Double(x + w * 0.15, y + h * 0.35, w * 0.7, h * 0.65)));
                return a;
            }
        }
    }

    private void desenharCabelo(Graphics2D g, Random r, int estilo, Color cor,
                                int x, int y, int w, int h, int cx, int cy) {
        g.setColor(cor);
        switch (estilo) {
            case 1: // topete arredondado
                g.fill(new Arc2D.Double(x - 4, y - 6, w + 8, h * 0.6, 0, 180, Arc2D.CHORD));
                break;
            case 3: { // espetado
                int picos = 5 + r.nextInt(3);
                double x0 = x + w * 0.05, larg = w * 0.90;
                Path2D.Double p = new Path2D.Double();
                p.moveTo(x0, y + h * 0.28);
                for (int i = 0; i < picos; i++) {
                    p.lineTo(x0 + larg * (i + 0.5) / picos, y - 30 - r.nextInt(18));
                    p.lineTo(x0 + larg * (i + 1.0) / picos, y + h * 0.10);
                }
                p.lineTo(x0 + larg, y + h * 0.28);
                p.closePath();
                g.fill(p);
                break;
            }
            case 4: // moicano
                g.fill(new RoundRectangle2D.Double(cx - 12, y - 40, 24, h * 0.45, 20, 20));
                break;
            case 5: // calvo com "coroa" nas laterais
                g.fill(new Ellipse2D.Double(x - 4, cy - 45, 28, 50));
                g.fill(new Ellipse2D.Double(x + w - 24, cy - 45, 28, 50));
                break;
            case 0: // quase careca: três fios
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = -1; i <= 1; i++) {
                    g.drawLine(cx + i * 8, y + 2, cx + i * 14, y - 16 - r.nextInt(8));
                }
                g.setStroke(TRACO);
                break;
            default: // case 2 (black power) já foi desenhado atrás da cabeça
                break;
        }
    }

    private void desenharOlho(Graphics2D g, Random r, int cx, int cy, int d) {
        Shape olho = new Ellipse2D.Double(cx - d / 2.0, cy - d / 2.0, d, d);
        g.setColor(Color.WHITE);
        g.fill(olho);
        g.setColor(CONTORNO);
        g.draw(olho);

        int p = Math.max(5, d / 3 + r.nextInt(3));                    // pupila
        int dx = r.nextInt(d / 3 + 1) - d / 6;                         // "vesgo"
        int dy = r.nextInt(d / 3 + 1) - d / 6;
        g.setColor(Color.BLACK);
        g.fill(new Ellipse2D.Double(cx + dx - p / 2.0, cy + dy - p / 2.0, p, p));
    }

    private void desenharSobrancelhas(Graphics2D g, Random r, Color cor, int cx, int afast,
                                      int olhoY, int tamE, int tamD) {
        g.setColor(cor);
        g.setStroke(new BasicStroke(3 + r.nextInt(5), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int incl = r.nextInt(17) - 8;
        g.drawLine(cx - afast - 16, olhoY - tamE / 2 - 8 - incl, cx - afast + 16, olhoY - tamE / 2 - 8 + incl);
        g.drawLine(cx + afast - 16, olhoY - tamD / 2 - 8 + incl, cx + afast + 16, olhoY - tamD / 2 - 8 - incl);
        if (r.nextInt(4) == 0) { // monocelha
            g.drawLine(cx - afast + 10, olhoY - 20, cx + afast - 10, olhoY - 20);
        }
        g.setStroke(TRACO);
    }

    private void desenharNariz(Graphics2D g, Random r, Color pele, int cx, int y) {
        g.setColor(pele.darker());
        g.setStroke(TRACO);
        switch (r.nextInt(3)) {
            case 0: { // batata
                int d = 18 + r.nextInt(18);
                g.fill(new Ellipse2D.Double(cx - d / 2.0, y - d / 2.0, d, d * 0.8));
                break;
            }
            case 1: // triângulo
                g.drawPolyline(new int[] {cx, cx - 12, cx + 8}, new int[] {y - 20, y + 10, y + 10}, 3);
                break;
            default: // "L" torto
                g.drawPolyline(new int[] {cx, cx + 6, cx - 6}, new int[] {y - 18, y + 12, y + 12}, 3);
                break;
        }
    }

    private void desenharBoca(Graphics2D g, Random r, int cx, int y) {
        int bl = 30 + r.nextInt(40);
        g.setColor(VERMELHO_ESCURO);
        g.setStroke(TRACO);
        switch (r.nextInt(5)) {
            case 0: // sorriso
                g.draw(new Arc2D.Double(cx - bl / 2.0, y - 12, bl, 24, 180, 180, Arc2D.OPEN));
                break;
            case 1: // bico
                g.draw(new Arc2D.Double(cx - bl / 2.0, y - 4, bl, 24, 0, 180, Arc2D.OPEN));
                break;
            case 2: { // boca aberta com um dente só
                Shape boca = new Ellipse2D.Double(cx - bl / 3.0, y - 10, bl * 2 / 3.0, 28);
                g.fill(boca);
                g.setColor(Color.WHITE);
                g.fillRect(cx - 5, y - 8, 10, 9);
                break;
            }
            case 3: // sorriso torto
                g.drawPolyline(new int[] {cx - bl / 2, cx, cx + bl / 2}, new int[] {y - 4, y + 6, y - 10}, 3);
                break;
            default: // dentuço
                g.drawLine(cx - bl / 2, y, cx + bl / 2, y);
                g.setColor(Color.WHITE);
                g.fillRect(cx - 9, y, 8, 14);
                g.fillRect(cx + 1, y, 8, 14);
                g.setColor(CONTORNO);
                g.drawRect(cx - 9, y, 8, 14);
                g.drawRect(cx + 1, y, 8, 14);
                break;
        }
    }

    // ------------------------------------------------------------ utilitários

    private void preencher(Graphics2D g, Shape forma, Color cor) {
        g.setColor(cor);
        g.fill(forma);
        g.setColor(CONTORNO);
        g.setStroke(TRACO);
        g.draw(forma);
    }

    private Color sortear(Random r, Color[] opcoes) {
        return opcoes[r.nextInt(opcoes.length)];
    }
}
