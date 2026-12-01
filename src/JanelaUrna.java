import javax.swing.*;
import java.awt.*;
import java.io.File;

public class JanelaUrna extends JFrame {
    private Urna urna;
    private Eleitor eleitorAtual = null;
    private String numeroDigitado = "";
    private boolean votoBranco = false;

    // Caixas de texto e rótulos da tela
    private JTextField campoTitulo = new JTextField(12);
    private JLabel lblEleitor = new JLabel();
    private JLabel lblNumero = new JLabel();
    private JLabel lblNome = new JLabel();
    private JLabel lblPartido = new JLabel();
    private JLabel lblAviso = new JLabel();
    private JLabel lblFoto = new JLabel("", SwingConstants.CENTER);

    public JanelaUrna(Urna urna) {
        this.urna = urna;

        setTitle("Urna Eletrônica");
        setSize(860, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centraliza na tela
        setLayout(new BorderLayout(10, 10));

        // 1. TOPO: Identificação do eleitor
        JPanel topo = new JPanel();
        topo.setBackground(Color.LIGHT_GRAY);
        JButton btnLiberar = new JButton("Liberar Urna");
        btnLiberar.addActionListener(e -> liberarUrna());

        topo.add(new JLabel("Título do Eleitor:"));
        topo.add(campoTitulo);
        topo.add(btnLiberar);
        add(topo, BorderLayout.NORTH);

        // 2. CENTRO: Visor da urna (textos na esquerda + foto na direita)
        JPanel visor = new JPanel(new BorderLayout(10, 10));
        visor.setBackground(Color.WHITE);
        visor.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));

        JPanel textos = new JPanel(new GridLayout(5, 1));
        textos.setBackground(Color.WHITE);

        lblEleitor.setFont(new Font("Arial", Font.PLAIN, 15));
        lblNumero.setFont(new Font("Arial", Font.BOLD, 28));
        lblNome.setFont(new Font("Arial", Font.BOLD, 20));
        lblPartido.setFont(new Font("Arial", Font.PLAIN, 18));
        lblAviso.setFont(new Font("Arial", Font.ITALIC, 13));

        textos.add(lblEleitor);
        textos.add(lblNumero);
        textos.add(lblNome);
        textos.add(lblPartido);
        textos.add(lblAviso);

        // Espaço da foto do candidato
        JPanel painelFoto = new JPanel();
        painelFoto.setBackground(Color.WHITE);
        painelFoto.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 15));
        lblFoto.setPreferredSize(new Dimension(145, 180));
        lblFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        painelFoto.add(lblFoto);

        visor.add(textos, BorderLayout.CENTER);
        visor.add(painelFoto, BorderLayout.EAST);
        add(visor, BorderLayout.CENTER);

        // 3. DIREITA: Teclado numérico + ações
        JPanel teclado = new JPanel(new BorderLayout(8, 8));
        teclado.setPreferredSize(new Dimension(280, 350));

        JPanel numeros = new JPanel(new GridLayout(4, 3, 6, 6));
        for (int i = 1; i <= 9; i++) {
            int digito = i;
            JButton btn = criarBotao(String.valueOf(digito), Color.DARK_GRAY, Color.WHITE);
            btn.addActionListener(e -> digitar(digito));
            numeros.add(btn);
        }
        numeros.add(new JLabel("")); // espaço vazio
        JButton btnZero = criarBotao("0", Color.DARK_GRAY, Color.WHITE);
        btnZero.addActionListener(e -> digitar(0));
        numeros.add(btnZero);
        numeros.add(new JLabel("")); // espaço vazio

        JPanel acoes = new JPanel(new GridLayout(1, 3, 6, 6));
        acoes.setPreferredSize(new Dimension(280, 50));

        JButton btnBranco = criarBotao("BRANCO", Color.WHITE, Color.BLACK);
        btnBranco.addActionListener(e -> {
            if (eleitorAtual != null) {
                numeroDigitado = "";
                votoBranco = true;
                atualizarTela();
            }
        });

        JButton btnCorrige = criarBotao("CORRIGE", Color.ORANGE, Color.BLACK);
        btnCorrige.addActionListener(e -> {
            numeroDigitado = "";
            votoBranco = false;
            atualizarTela();
        });

        JButton btnConfirma = criarBotao("CONFIRMA", new Color(40, 160, 70), Color.WHITE);
        btnConfirma.addActionListener(e -> confirmarVoto());

        acoes.add(btnBranco);
        acoes.add(btnCorrige);
        acoes.add(btnConfirma);

        teclado.add(numeros, BorderLayout.CENTER);
        teclado.add(acoes, BorderLayout.SOUTH);
        add(teclado, BorderLayout.EAST);

        // 4. RODAPÉ: Colinha, Cadastros e Boletim
        JPanel rodape = new JPanel();

        JButton btnColinha = new JButton("Colinha (Ver Candidatos)");
        btnColinha.addActionListener(e -> JOptionPane.showMessageDialog(this, urna.listarCandidatos()));

        JButton btnNovoEleitor = new JButton("Cadastrar Eleitor");
        btnNovoEleitor.addActionListener(e -> cadastrarEleitor());

        JButton btnNovoCand = new JButton("Cadastrar Candidato");
        btnNovoCand.addActionListener(e -> cadastrarCandidato());

        JButton btnBoletim = new JButton("Boletim de Urna");
        btnBoletim.addActionListener(e -> JOptionPane.showMessageDialog(this, urna.gerarTextoBoletim()));

        rodape.add(btnColinha);
        rodape.add(btnNovoEleitor);
        rodape.add(btnNovoCand);
        rodape.add(btnBoletim);
        add(rodape, BorderLayout.SOUTH);

        atualizarTela();
    }

    // Método auxiliar só para não repetir código de cor e fonte nos botões
    private JButton criarBotao(String texto, Color fundo, Color letra) {
        JButton btn = new JButton(texto);
        btn.setBackground(fundo);
        btn.setForeground(letra);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setOpaque(true);
        return btn;
    }

    // --- FOTOS ---

    private void mostrarFoto(int numero) {
        lblFoto.setVisible(true);

        File arquivo = new File("fotos/" + numero + ".jpg");
        if (!arquivo.exists()) {
            arquivo = new File("fotos/" + numero + ".png");
        }

        if (arquivo.exists()) {
            ImageIcon icone = new ImageIcon(arquivo.getPath());
            Image imagemAjustada = icone.getImage().getScaledInstance(140, 175, Image.SCALE_SMOOTH);
            lblFoto.setIcon(new ImageIcon(imagemAjustada));
            lblFoto.setText("");
        } else {
            lblFoto.setIcon(null);
            lblFoto.setText("Sem foto");
        }
    }

    private void limparFoto() {
        lblFoto.setIcon(null);
        lblFoto.setText("");
        lblFoto.setVisible(false);
    }

    // --- LÓGICA DOS BOTÕES ---

    private void liberarUrna() {
        String titulo = campoTitulo.getText().trim();
        Eleitor eleitor = urna.buscarEleitor(titulo);

        if (eleitor == null) {
            JOptionPane.showMessageDialog(this, "Eleitor não encontrado! Cadastre primeiro.");
            return;
        }
        if (eleitor.isJaVotou()) {
            JOptionPane.showMessageDialog(this, "O eleitor " + eleitor.getNome() + " já votou!");
            return;
        }

        eleitorAtual = eleitor;
        numeroDigitado = "";
        votoBranco = false;
        campoTitulo.setText("");
        atualizarTela();
    }

    private void digitar(int numero) {
        if (eleitorAtual == null || votoBranco || numeroDigitado.length() >= 2) {
            return;
        }
        numeroDigitado += numero;
        atualizarTela();
    }

    private void confirmarVoto() {
        if (eleitorAtual == null) {
            return;
        }
        if (!votoBranco && numeroDigitado.length() < 2) {
            JOptionPane.showMessageDialog(this, "Digite os 2 números do candidato ou aperte BRANCO.");
            return;
        }

        int numeroFinal;
        if (votoBranco) {
            numeroFinal = 0; // Na Urna, 0 representa BRANCO
        } else {
            numeroFinal = Integer.parseInt(numeroDigitado);
            if (numeroFinal == 0) {
                numeroFinal = -1; // Se digitou "00", vira NULO
            }
        }

        urna.votar(eleitorAtual.getTitulo(), numeroFinal);
        JOptionPane.showMessageDialog(this, "FIM! Voto registrado com sucesso.");

        // Trava a urna novamente para o próximo eleitor
        eleitorAtual = null;
        numeroDigitado = "";
        votoBranco = false;
        atualizarTela();
    }

    private void atualizarTela() {
        if (eleitorAtual == null) {
            lblEleitor.setText("  URNA BLOQUEADA");
            lblNumero.setText("  Aguardando eleitor...");
            lblNome.setText("  Digite seu título acima e clique em 'Liberar Urna'.");
            lblPartido.setText("");
            lblAviso.setText("  Dica: clique em 'Colinha' abaixo para ver os candidatos.");
            limparFoto();
            return;
        }

        lblEleitor.setText("  Eleitor: " + eleitorAtual.getNome());

        if (votoBranco) {
            lblNumero.setText("  VOTO EM BRANCO");
            lblNome.setText("");
            lblPartido.setText("");
            lblAviso.setText("  Aperte CONFIRMA ou CORRIGE.");
            limparFoto();
            return;
        }

        lblNumero.setText("  Número: " + numeroDigitado);

        if (numeroDigitado.length() < 2) {
            lblNome.setText("");
            lblPartido.setText("");
            lblAviso.setText("  Digite os 2 números do candidato ou aperte BRANCO.");
            limparFoto();
        } else {
            int num = Integer.parseInt(numeroDigitado);
            Candidato cand = urna.buscarCandidato(num);

            if (cand != null) {
                lblNome.setText("  Nome: " + cand.getNome());
                lblPartido.setText("  Partido: " + cand.getPartido());
                mostrarFoto(cand.getNumero());
            } else {
                lblNome.setText("  NÚMERO ERRADO");
                lblPartido.setText("  VOTO NULO");
                limparFoto();
            }
            lblAviso.setText("  Aperte CONFIRMA ou CORRIGE.");
        }
    }

    private void cadastrarEleitor() {
        String nome = JOptionPane.showInputDialog(this, "Nome do eleitor:");
        if (nome == null || nome.trim().isEmpty()) return;

        String titulo = JOptionPane.showInputDialog(this, "Número do título:");
        if (titulo == null || titulo.trim().isEmpty()) return;

        if (urna.buscarEleitor(titulo.trim()) != null) {
            JOptionPane.showMessageDialog(this, "Já existe um eleitor com esse título!");
            return;
        }

        urna.cadastrarEleitor(new Eleitor(nome.trim(), titulo.trim()));
        JOptionPane.showMessageDialog(this, "Eleitor cadastrado com sucesso!");
    }

    private void cadastrarCandidato() {
        String nome = JOptionPane.showInputDialog(this, "Nome do candidato:");
        if (nome == null || nome.trim().isEmpty()) return;

        String numTexto = JOptionPane.showInputDialog(this, "Número do candidato (2 dígitos, ex: 15):");
        if (numTexto == null || numTexto.trim().isEmpty()) return;

        String partido = JOptionPane.showInputDialog(this, "Partido:");
        if (partido == null || partido.trim().isEmpty()) return;

        try {
            int numero = Integer.parseInt(numTexto.trim());
            if (numero < 10 || numero > 99) {
                JOptionPane.showMessageDialog(this, "Digite um número entre 10 e 99.");
                return;
            }
            if (urna.buscarCandidato(numero) != null) {
                JOptionPane.showMessageDialog(this, "Já existe um candidato com esse número!");
                return;
            }
            urna.cadastrarCandidato(new Candidato(nome.trim(), numero, partido.trim()));
            JOptionPane.showMessageDialog(this, "Candidato cadastrado com sucesso!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite apenas números no campo de número!");
        }
    }
}