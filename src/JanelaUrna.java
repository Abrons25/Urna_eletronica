import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Janela da urna. Monta os painéis, recebe os cliques do teclado (Acoes),
 * repassa tudo ao ControladorVotacao e manda a tela se redesenhar.
 *
 * Duas "cartas" (CardLayout):
 *   - identificação: o mesário digita o título (ou o nome) do eleitor
 *   - votação: tela + teclado
 */
public class JanelaUrna extends JFrame implements PainelTeclado.Acoes {

    private static final Color COR_CORPO = new Color(0xD9D7CE);
    private static final String CARTA_IDENTIFICACAO = "identificacao";
    private static final String CARTA_VOTACAO = "votacao";
    private static final int MS_TELA_FIM = 3000;

    private final ControladorVotacao controlador;
    private final PainelTela tela;
    private final CardLayout cartas = new CardLayout();
    private final JPanel raiz = new JPanel(cartas);
    private final JTextField campoTitulo = new JTextField(14);
    private final JLabel rotuloErro = new JLabel(" ");

    /** true enquanto um eleitor está na cabine (e ainda não apareceu o FIM). */
    private boolean votando;

    public JanelaUrna(Urna urna) {
        super("Urna Eletrônica");
        this.controlador = new ControladorVotacao(urna);
        this.tela = new PainelTela(controlador, new SeletorImagemCandidato());

        JPanel painelVotacao = criarPainelVotacao();
        raiz.add(criarPainelIdentificacao(), CARTA_IDENTIFICACAO);
        raiz.add(painelVotacao, CARTA_VOTACAO);

        setJMenuBar(criarMenu());
        setContentPane(raiz);
        instalarAtalhos(painelVotacao);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------ montagem

    private JPanel criarPainelIdentificacao() {
        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(COR_CORPO);

        JLabel titulo = new JLabel("URNA ELETRÔNICA", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 34));
        titulo.setAlignmentX(0.5f);

        JLabel instrucao = new JLabel("Mesário: digite o título ou o nome do eleitor para liberar a urna");
        instrucao.setFont(new Font("SansSerif", Font.PLAIN, 15));
        instrucao.setAlignmentX(0.5f);

        campoTitulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        campoTitulo.setHorizontalAlignment(JTextField.CENTER);
        campoTitulo.setMaximumSize(new Dimension(400, 44));
        campoTitulo.addActionListener(e -> liberarEleitor());

        JButton liberar = new JButton("Liberar urna");
        liberar.setFont(new Font("SansSerif", Font.BOLD, 16));
        liberar.setAlignmentX(0.5f);
        liberar.addActionListener(e -> liberarEleitor());

        rotuloErro.setForeground(new Color(0xB00020));
        rotuloErro.setFont(new Font("SansSerif", Font.PLAIN, 14));
        rotuloErro.setAlignmentX(0.5f);

        Box caixa = Box.createVerticalBox();
        caixa.add(titulo);
        caixa.add(Box.createVerticalStrut(24));
        caixa.add(instrucao);
        caixa.add(Box.createVerticalStrut(14));
        caixa.add(campoTitulo);
        caixa.add(Box.createVerticalStrut(14));
        caixa.add(liberar);
        caixa.add(Box.createVerticalStrut(14));
        caixa.add(rotuloErro);
        fundo.add(caixa);
        return fundo;
    }

    private JPanel criarPainelVotacao() {
        JPanel painel = new JPanel(new BorderLayout(20, 0));
        painel.setBackground(COR_CORPO);
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painel.add(tela, BorderLayout.CENTER);
        painel.add(new PainelTeclado(this), BorderLayout.EAST);
        return painel;
    }

    private JMenuBar criarMenu() {
        JMenuItem novoEleitor = new JMenuItem("Cadastrar eleitor...");
        novoEleitor.addActionListener(e -> cadastrarEleitor());
        JMenuItem novoCandidato = new JMenuItem("Cadastrar candidato...");
        novoCandidato.addActionListener(e -> cadastrarCandidato());
        JMenuItem boletim = new JMenuItem("Emitir boletim de urna");
        boletim.addActionListener(e -> emitirBoletim());

        JMenu menu = new JMenu("Mesário");
        menu.add(novoEleitor);
        menu.add(novoCandidato);
        menu.addSeparator();
        menu.add(boletim);

        JMenuBar barra = new JMenuBar();
        barra.add(menu);
        return barra;
    }

    /**
     * Teclado físico: 0-9 (também o numérico), B = branco, Backspace = corrige,
     * Enter = confirma. Os atalhos ficam no painel de votação, então só valem
     * quando ele está visível (não atrapalham a digitação do título).
     */
    private void instalarAtalhos(JPanel painelVotacao) {
        for (int d = 0; d <= 9; d++) {
            final int numero = d;
            atalho(painelVotacao, KeyEvent.VK_0 + d, "d" + d, () -> digito(numero));
            atalho(painelVotacao, KeyEvent.VK_NUMPAD0 + d, "n" + d, () -> digito(numero));
        }
        atalho(painelVotacao, KeyEvent.VK_B, "branco", this::branco);
        atalho(painelVotacao, KeyEvent.VK_BACK_SPACE, "corrige", this::corrige);
        atalho(painelVotacao, KeyEvent.VK_ENTER, "confirma", this::confirma);
    }

    private void atalho(JPanel painel, int tecla, String nome, Runnable acao) {
        painel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla, 0), nome);
        painel.getActionMap().put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acao.run();
            }
        });
    }

    // ------------------------------------------------------------ fluxo da votação

    private void liberarEleitor() {
        String erro = controlador.liberarEleitor(campoTitulo.getText());
        if (erro != null) {
            rotuloErro.setText(erro);
            campoTitulo.selectAll();
            return;
        }
        rotuloErro.setText(" ");
        campoTitulo.setText("");
        votando = true;
        tela.setFim(false);
        cartas.show(raiz, CARTA_VOTACAO);
    }

    @Override
    public void digito(int numero) {
        if (!votando) {
            return;
        }
        controlador.digitar(numero);
        tela.atualizar();
    }

    @Override
    public void branco() {
        if (!votando) {
            return;
        }
        controlador.branco();
        tela.atualizar();
    }

    @Override
    public void corrige() {
        if (!votando) {
            return;
        }
        controlador.corrige();
        tela.atualizar();
    }

    @Override
    public void confirma() {
        if (!votando || !controlador.podeConfirmar()) {
            return;
        }
        if (!controlador.confirma()) {
            JOptionPane.showMessageDialog(this, "Não foi possível computar o voto.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        votando = false;
        Toolkit.getDefaultToolkit().beep();
        tela.setFim(true);

        Timer volta = new Timer(MS_TELA_FIM, e -> {
            cartas.show(raiz, CARTA_IDENTIFICACAO);
            campoTitulo.requestFocusInWindow();
        });
        volta.setRepeats(false);
        volta.start();
    }

    // ------------------------------------------------------------ menu do mesário

    private void cadastrarEleitor() {
        if (eleitorNaCabine()) {
            return;
        }
        JTextField nome = new JTextField(20);
        JTextField titulo = new JTextField(20);
        Object[] campos = {"Nome completo:", nome, "Número do título:", titulo};
        if (confirmar(campos, "Cadastrar eleitor")) {
            mostrarResultado(controlador.cadastrarEleitor(nome.getText(), titulo.getText()),
                    "Eleitor cadastrado.");
        }
    }

    private void cadastrarCandidato() {
        if (eleitorNaCabine()) {
            return;
        }
        JTextField nome = new JTextField(20);
        JTextField numero = new JTextField(20);
        JTextField partido = new JTextField(20);
        Object[] campos = {
                "Nome do candidato:", nome,
                "Número (" + ControladorVotacao.DIGITOS + " dígitos):", numero,
                "Partido:", partido
        };
        if (confirmar(campos, "Cadastrar candidato")) {
            mostrarResultado(controlador.cadastrarCandidato(nome.getText(), numero.getText(), partido.getText()),
                    "Candidato cadastrado.");
        }
    }

    private void emitirBoletim() {
        JTextArea texto = new JTextArea(controlador.gerarBoletim(), 14, 52);
        texto.setEditable(false);
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JOptionPane.showMessageDialog(this, new JScrollPane(texto), "Boletim de Urna",
                JOptionPane.PLAIN_MESSAGE);
    }

    private boolean confirmar(Object[] campos, String titulo) {
        return JOptionPane.showConfirmDialog(this, campos, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private void mostrarResultado(String erro, String sucesso) {
        if (erro != null) {
            JOptionPane.showMessageDialog(this, erro, "Não foi possível cadastrar", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, sucesso, "Pronto", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private boolean eleitorNaCabine() {
        if (votando) {
            JOptionPane.showMessageDialog(this, "Aguarde: há um eleitor votando.",
                    "Urna em uso", JOptionPane.WARNING_MESSAGE);
        }
        return votando;
    }
}