/*
 * Arquivo: JanelaUrna.java
 * Descricao: Janela principal da urna eletronica construida com Java Swing.
 */
package view;

import controller.UrnaControlador;
import java.awt.*;
import java.io.File;
import javax.swing.*;
import model.Candidato;
import model.Eleitor;
import model.Urna;

/**
 * Apresenta o visor, foto do candidato, teclado numerico e comandos do mesario.
 */
public class JanelaUrna extends JFrame {

    private UrnaControlador controlador;
    private JTextField campoTitulo;
    private JButton botaoLiberar;
    private JLabel rotuloEleitor;
    private JLabel rotuloCargo;
    private JLabel rotuloNumero;
    private JLabel rotuloNome;
    private JLabel rotuloPartido;
    private JLabel rotuloAviso;
    private JLabel rotuloFoto;

    public JanelaUrna(UrnaControlador controlador) {
        this.controlador = controlador;

        setTitle("Urna Eletronica Simplificada");
        setSize(880, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelTopo(), BorderLayout.NORTH);
        add(criarPainelVisor(), BorderLayout.CENTER);
        add(criarPainelTeclado(), BorderLayout.EAST);
        add(criarPainelRodape(), BorderLayout.SOUTH);

        atualizarTela();
    }

    private JPanel criarPainelTopo() {
        JPanel painelTopo = new JPanel();
        painelTopo.setBackground(Color.LIGHT_GRAY);

        campoTitulo = new JTextField(12);
        botaoLiberar = new JButton("Liberar Urna");
        botaoLiberar.addActionListener(evento -> liberarUrna());

        painelTopo.add(new JLabel("Titulo do Eleitor:"));
        painelTopo.add(campoTitulo);
        painelTopo.add(botaoLiberar);

        return painelTopo;
    }

    private JPanel criarPainelVisor() {
        JPanel painelVisor = new JPanel(new BorderLayout(10, 10));
        painelVisor.setBackground(Color.WHITE);
        painelVisor.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));

        JPanel painelTextos = new JPanel(new GridLayout(6, 1));
        painelTextos.setBackground(Color.WHITE);

        rotuloEleitor = new JLabel();
        rotuloCargo = new JLabel();
        rotuloNumero = new JLabel();
        rotuloNome = new JLabel();
        rotuloPartido = new JLabel();
        rotuloAviso = new JLabel();

        rotuloEleitor.setFont(new Font("Arial", Font.PLAIN, 14));
        rotuloCargo.setFont(new Font("Arial", Font.BOLD, 22));
        rotuloNumero.setFont(new Font("Arial", Font.BOLD, 26));
        rotuloNome.setFont(new Font("Arial", Font.BOLD, 19));
        rotuloPartido.setFont(new Font("Arial", Font.PLAIN, 17));
        rotuloAviso.setFont(new Font("Arial", Font.ITALIC, 13));

        painelTextos.add(rotuloEleitor);
        painelTextos.add(rotuloCargo);
        painelTextos.add(rotuloNumero);
        painelTextos.add(rotuloNome);
        painelTextos.add(rotuloPartido);
        painelTextos.add(rotuloAviso);

        JPanel painelFoto = new JPanel();
        painelFoto.setBackground(Color.WHITE);
        painelFoto.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 15));

        rotuloFoto = new JLabel("", SwingConstants.CENTER);
        rotuloFoto.setPreferredSize(new Dimension(145, 180));
        rotuloFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        painelFoto.add(rotuloFoto);

        painelVisor.add(painelTextos, BorderLayout.CENTER);
        painelVisor.add(painelFoto, BorderLayout.EAST);

        return painelVisor;
    }

    private JPanel criarPainelTeclado() {
        JPanel painelTeclado = new JPanel(new BorderLayout(8, 8));
        painelTeclado.setPreferredSize(new Dimension(285, 360));

        JPanel painelNumeros = new JPanel(new GridLayout(4, 3, 6, 6));
        for (int i = 1; i <= 9; i++) {
            int digito = i;
            JButton botaoNumero = criarBotao(String.valueOf(digito), Color.DARK_GRAY, Color.WHITE);
            botaoNumero.addActionListener(evento -> {
                controlador.digitarNumero(digito);
                atualizarTela();
            });
            painelNumeros.add(botaoNumero);
        }

        painelNumeros.add(new JLabel(""));
        JButton botaoZero = criarBotao("0", Color.DARK_GRAY, Color.WHITE);
        botaoZero.addActionListener(evento -> {
            controlador.digitarNumero(0);
            atualizarTela();
        });
        painelNumeros.add(botaoZero);
        painelNumeros.add(new JLabel(""));

        JPanel painelAcoes = new JPanel(new GridLayout(1, 3, 6, 6));
        painelAcoes.setPreferredSize(new Dimension(285, 52));

        JButton botaoBranco = criarBotao("BRANCO", Color.WHITE, Color.BLACK);
        botaoBranco.addActionListener(evento -> {
            controlador.selecionarBranco();
            atualizarTela();
        });

        JButton botaoCorrige = criarBotao("CORRIGE", Color.ORANGE, Color.BLACK);
        botaoCorrige.addActionListener(evento -> {
            controlador.corrigirVoto();
            atualizarTela();
        });

        JButton botaoConfirma = criarBotao("CONFIRMA", new Color(40, 160, 70), Color.WHITE);
        botaoConfirma.addActionListener(evento -> processarConfirmacao());

        painelAcoes.add(botaoBranco);
        painelAcoes.add(botaoCorrige);
        painelAcoes.add(botaoConfirma);

        painelTeclado.add(painelNumeros, BorderLayout.CENTER);
        painelTeclado.add(painelAcoes, BorderLayout.SOUTH);

        return painelTeclado;
    }

    private JPanel criarPainelRodape() {
        JPanel painelRodape = new JPanel();

        JButton botaoColinha = new JButton("Colinha (Ver Candidatos)");
        botaoColinha.addActionListener(evento ->
                JOptionPane.showMessageDialog(this, controlador.obterColinhaCandidatos()));

        JButton botaoCadastrarEleitor = new JButton("Cadastrar Eleitor");
        botaoCadastrarEleitor.addActionListener(evento -> abrirCadastroEleitor());

        JButton botaoCadastrarCandidato = new JButton("Cadastrar Candidato");
        botaoCadastrarCandidato.addActionListener(evento -> abrirCadastroCandidato());

        painelRodape.add(botaoColinha);
        painelRodape.add(botaoCadastrarEleitor);
        painelRodape.add(botaoCadastrarCandidato);

        return painelRodape;
    }

    private JButton criarBotao(String texto, Color corFundo, Color corLetra) {
        JButton botao = new JButton(texto);
        botao.setBackground(corFundo);
        botao.setForeground(corLetra);
        botao.setFont(new Font("Arial", Font.BOLD, 13));
        botao.setOpaque(true);
        return botao;
    }

    private void liberarUrna() {
        String mensagemErro = controlador.liberarEleitor(campoTitulo.getText());
        if (mensagemErro != null) {
            JOptionPane.showMessageDialog(this, mensagemErro, "Atencao", JOptionPane.WARNING_MESSAGE);
            return;
        }
        campoTitulo.setText("");
        atualizarTela();
    }

    private void processarConfirmacao() {
        String resultado = controlador.confirmarAcao();

        if (UrnaControlador.RESULTADO_INICIOU.equals(resultado)) {
            Toolkit.getDefaultToolkit().beep();
            JanelaRelatorio janelaInicial = new JanelaRelatorio(
                    "Relatorio Inicial - Zeresima",
                    controlador.gerarRelatorioInicial()
            );
            janelaInicial.setVisible(true);
        } else if (UrnaControlador.RESULTADO_SENHA_INVALIDA.equals(resultado)) {
            JOptionPane.showMessageDialog(this, "Senha incorreta! Digite 99999 e aperte CONFIRMA.");
        } else if (UrnaControlador.RESULTADO_INCOMPLETO.equals(resultado)) {
            JOptionPane.showMessageDialog(this, "Digite os 2 numeros do candidato ou aperte BRANCO.");
        } else if (UrnaControlador.RESULTADO_PROXIMO_CARGO.equals(resultado)) {
            Toolkit.getDefaultToolkit().beep();
        } else if (UrnaControlador.RESULTADO_VOTO_FINALIZADO.equals(resultado)) {
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(this, "FIM! Votos de Governador e Presidente registrados.");
        } else if (UrnaControlador.RESULTADO_ENCERRADA.equals(resultado)) {
            Toolkit.getDefaultToolkit().beep();
            JanelaRelatorio janelaFinal = new JanelaRelatorio(
                    "Relatorio Final da Eleicao",
                    controlador.gerarRelatorioFinal()
            );
            janelaFinal.setVisible(true);
        }

        atualizarTela();
    }

    private void atualizarTela() {
        int etapa = controlador.getEtapaAtual();
        boolean liberarCampoTitulo = (etapa == UrnaControlador.ETAPA_AGUARDANDO_ELEITOR);
        campoTitulo.setEnabled(liberarCampoTitulo);
        botaoLiberar.setEnabled(liberarCampoTitulo);

        if (etapa == UrnaControlador.ETAPA_AGUARDANDO_INICIO) {
            rotuloEleitor.setText("  URNA FECHADA");
            rotuloCargo.setText("  INICIAR VOTACAO");
            rotuloNumero.setText("  Senha: " + controlador.getDigitosInformados());
            rotuloNome.setText("  Digite 99999 no teclado e aperte CONFIRMA.");
            rotuloPartido.setText("");
            rotuloAviso.setText("  O relatorio inicial zerado sera exibido ao iniciar.");
            limparFoto();
            return;
        }

        if (etapa == UrnaControlador.ETAPA_AGUARDANDO_ELEITOR) {
            rotuloEleitor.setText("  URNA PRONTA PARA VOTACAO");
            rotuloCargo.setText("  AGUARDANDO ELEITOR");
            String digitos = controlador.getDigitosInformados();
            if (digitos.isEmpty()) {
                rotuloNumero.setText("  Informe o titulo no topo.");
            } else {
                rotuloNumero.setText("  Senha encerramento: " + digitos);
            }
            rotuloNome.setText("  Para votar: digite o titulo acima e clique em Liberar.");
            rotuloPartido.setText("  Para encerrar: digite 99999 e aperte CONFIRMA.");
            rotuloAviso.setText("  Clique em 'Colinha' abaixo para consultar os candidatos.");
            limparFoto();
            return;
        }

        if (etapa == UrnaControlador.ETAPA_ENCERRADA) {
            rotuloEleitor.setText("  ELEICAO ENCERRADA");
            rotuloCargo.setText("  URNA BLOQUEADA");
            rotuloNumero.setText("  FIM DA VOTACAO");
            rotuloNome.setText("  O relatorio final foi aberto em uma nova janela.");
            rotuloPartido.setText("");
            rotuloAviso.setText("");
            limparFoto();
            return;
        }

        Eleitor eleitor = controlador.getEleitorAtual();
        String cargoAtual = controlador.obterCargoAtual();
        rotuloEleitor.setText("  Eleitor: " + eleitor.getNome());
        rotuloCargo.setText("  SEU VOTO PARA: " + cargoAtual);

        if (controlador.isVotoEmBranco()) {
            rotuloNumero.setText("  VOTO EM BRANCO");
            rotuloNome.setText("");
            rotuloPartido.setText("");
            rotuloAviso.setText("  Aperte CONFIRMA para confirmar ou CORRIGE para reiniciar.");
            limparFoto();
            return;
        }

        String digitos = controlador.getDigitosInformados();
        rotuloNumero.setText("  Numero: " + digitos);

        if (digitos.length() < UrnaControlador.QUANTIDADE_DIGITOS_CANDIDATO) {
            rotuloNome.setText("");
            rotuloPartido.setText("");
            rotuloAviso.setText("  Digite os 2 numeros do candidato ou aperte BRANCO.");
            limparFoto();
        } else {
            Candidato candidato = controlador.obterCandidatoAtual();
            if (candidato != null) {
                rotuloNome.setText("  Nome: " + candidato.getNome());
                rotuloPartido.setText("  Partido: " + candidato.getPartido());
                mostrarFoto(cargoAtual, candidato.getNumero());
            } else {
                rotuloNome.setText("  NUMERO ERRADO");
                rotuloPartido.setText("  VOTO NULO");
                limparFoto();
            }
            rotuloAviso.setText("  Aperte CONFIRMA para confirmar ou CORRIGE para reiniciar.");
        }
    }

    private void mostrarFoto(String cargo, int numero) {
        rotuloFoto.setVisible(true);
        File arquivo = buscarArquivoFoto(cargo, numero);

        if (arquivo != null) {
            ImageIcon icone = new ImageIcon(arquivo.getPath());
            Image imagemAjustada = icone.getImage().getScaledInstance(140, 175, Image.SCALE_SMOOTH);
            rotuloFoto.setIcon(new ImageIcon(imagemAjustada));
            rotuloFoto.setText("");
        } else {
            rotuloFoto.setIcon(null);
            rotuloFoto.setText("Sem foto");
        }
    }

    private File buscarArquivoFoto(String cargo, int numero) {
        String cargoMinusculo = cargo.toLowerCase();
        String[] caminhos = {
                "fotos/" + cargoMinusculo + "_" + numero + ".jpg",
                "fotos/" + cargoMinusculo + "_" + numero + ".png",
                "fotos/" + numero + ".jpg",
                "fotos/" + numero + ".png"
        };

        for (String caminho : caminhos) {
            File arquivo = new File(caminho);
            if (arquivo.exists()) {
                return arquivo;
            }
        }
        return null;
    }

    private void limparFoto() {
        rotuloFoto.setIcon(null);
        rotuloFoto.setText("");
        rotuloFoto.setVisible(false);
    }

    private void abrirCadastroEleitor() {
        if (controlador.getEtapaAtual() == UrnaControlador.ETAPA_ENCERRADA) {
            JOptionPane.showMessageDialog(this, "A eleicao ja foi encerrada.");
            return;
        }

        String nome = JOptionPane.showInputDialog(this, "Nome completo do eleitor:");
        if (nome == null) {
            return;
        }

        String titulo = JOptionPane.showInputDialog(this, "Numero do titulo:");
        if (titulo == null) {
            return;
        }

        String mensagemErro = controlador.cadastrarEleitor(nome, titulo);
        if (mensagemErro != null) {
            JOptionPane.showMessageDialog(this, mensagemErro, "Erro", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Eleitor cadastrado com sucesso!");
        }
    }

    private void abrirCadastroCandidato() {
        if (controlador.getEtapaAtual() == UrnaControlador.ETAPA_ENCERRADA) {
            JOptionPane.showMessageDialog(this, "A eleicao ja foi encerrada.");
            return;
        }

        String[] opcoesCargo = {Urna.CARGO_GOVERNADOR, Urna.CARGO_PRESIDENTE};
        int escolha = JOptionPane.showOptionDialog(
                this,
                "Selecione o cargo do candidato:",
                "Cargo",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoesCargo,
                opcoesCargo[0]
        );
        if (escolha < 0) {
            return;
        }
        String cargoSelecionado = opcoesCargo[escolha];

        String nome = JOptionPane.showInputDialog(this, "Nome do candidato:");
        if (nome == null) {
            return;
        }

        String numeroTexto = JOptionPane.showInputDialog(this, "Numero do candidato (2 digitos, ex: 15):");
        if (numeroTexto == null) {
            return;
        }

        String partido = JOptionPane.showInputDialog(this, "Partido:");
        if (partido == null) {
            return;
        }

        String mensagemErro = controlador.cadastrarCandidato(nome, numeroTexto, partido, cargoSelecionado);
        if (mensagemErro != null) {
            JOptionPane.showMessageDialog(this, mensagemErro, "Erro", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Candidato cadastrado com sucesso!");
        }
    }
}