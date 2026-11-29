import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.List;

/**
 * Controlador (sem nenhum código Swing): guarda o estado do voto em andamento
 * e conversa com a Urna do back-end. A interface só chama estes métodos e
 * se redesenha com base no que o controlador informa.
 */
public class ControladorVotacao {

    /** Quantidade de dígitos do número do candidato (12, 45, 77...). */
    public static final int DIGITOS = 2;

    /** O que a tela deve mostrar no momento. */
    public enum Previa { VAZIA, DIGITANDO, CANDIDATO, NULO, BRANCO }

    private final Urna urna;
    private final StringBuilder digitos = new StringBuilder();
    private Eleitor eleitorAtual;
    private boolean votoEmBranco;

    public ControladorVotacao(Urna urna) {
        this.urna = urna;
    }

    // ------------------------------------------------------ identificação

    /**
     * Libera o eleitor pelo TÍTULO ou, se a Urna souber buscar por nome
     * (UrnaComBuscaPorNome), pelo NOME.
     *
     * @return mensagem de erro, ou null se o eleitor foi liberado para votar.
     */
    public String liberarEleitor(String entrada) {
        entrada = entrada.trim();
        if (entrada.isEmpty()) {
            return "Digite o título (ou o nome) do eleitor.";
        }
        Eleitor eleitor = urna.buscarEleitor(entrada); // 1) tenta como título
        if (eleitor == null && urna instanceof UrnaComBuscaPorNome) { // 2) tenta como nome
            List<Eleitor> encontrados = ((UrnaComBuscaPorNome) urna).buscarEleitoresPorNome(entrada);
            if (encontrados.size() > 1) {
                return "Há mais de um eleitor chamado \"" + entrada + "\". Digite o número do título.";
            }
            if (encontrados.size() == 1) {
                eleitor = encontrados.get(0);
            }
        }
        if (eleitor == null) {
            return "Eleitor não encontrado. Confira o título/nome ou cadastre no menu Mesário.";
        }
        if (eleitor.isJaVotou()) {
            return eleitor.getNome() + " já votou nesta eleição.";
        }
        eleitorAtual = eleitor;
        limpar();
        return null;
    }

    public Eleitor getEleitorAtual() {
        return eleitorAtual;
    }

    // ------------------------------------------------------ teclado

    public void digitar(int digito) {
        if (eleitorAtual == null || votoEmBranco || digitos.length() >= DIGITOS) {
            return;
        }
        digitos.append(digito);
    }

    public void branco() {
        if (eleitorAtual == null) {
            return;
        }
        digitos.setLength(0);
        votoEmBranco = true;
    }

    public void corrige() {
        limpar();
    }

    public boolean podeConfirmar() {
        Previa p = getPrevia();
        return p == Previa.CANDIDATO || p == Previa.NULO || p == Previa.BRANCO;
    }

    /** @return true se o voto foi computado pela Urna. */
    public boolean confirma() {
        if (eleitorAtual == null || !podeConfirmar()) {
            return false;
        }
        int numero;
        if (votoEmBranco) {
            numero = 0;
        } else {
            numero = Integer.parseInt(digitos.toString());
            if (numero == 0) {
                numero = -1; // "00" digitado é NULO; na Urna o 0 é reservado ao BRANCO
            }
        }
        boolean ok = urna.votar(eleitorAtual.getTitulo(), numero);
        if (ok) {
            eleitorAtual = null;
            limpar();
        }
        return ok;
    }

    // ------------------------------------------------------ estado para a tela

    public Previa getPrevia() {
        if (votoEmBranco) {
            return Previa.BRANCO;
        }
        if (digitos.length() == 0) {
            return Previa.VAZIA;
        }
        if (digitos.length() < DIGITOS) {
            return Previa.DIGITANDO;
        }
        return getCandidatoAtual() != null ? Previa.CANDIDATO : Previa.NULO;
    }

    public Candidato getCandidatoAtual() {
        if (votoEmBranco || digitos.length() < DIGITOS) {
            return null;
        }
        return urna.buscarCandidato(Integer.parseInt(digitos.toString()));
    }

    public String getDigitos() {
        return digitos.toString();
    }

    // ------------------------------------------------------ cadastros

    /** @return mensagem de erro, ou null se cadastrou. */
    public String cadastrarEleitor(String nome, String titulo) {
        nome = nome.trim();
        titulo = titulo.trim();
        if (nome.isEmpty() || titulo.isEmpty()) {
            return "Preencha o nome e o número do título.";
        }
        if (urna.buscarEleitor(titulo) != null) {
            return "Já existe um eleitor com o título " + titulo + ".";
        }
        urna.cadastrarEleitor(new Eleitor(nome, titulo));
        return null;
    }

    /** @return mensagem de erro, ou null se cadastrou. */
    public String cadastrarCandidato(String nome, String numeroTexto, String partido) {
        nome = nome.trim();
        partido = partido.trim();
        if (nome.isEmpty() || partido.isEmpty() || numeroTexto.trim().isEmpty()) {
            return "Preencha nome, número e partido.";
        }
        int numero;
        try {
            numero = Integer.parseInt(numeroTexto.trim());
        } catch (NumberFormatException e) {
            return "O número deve conter apenas dígitos.";
        }
        int maximo = (int) Math.pow(10, DIGITOS) - 1;
        if (numero < 1 || numero > maximo) {
            return "O número deve ter " + DIGITOS + " dígitos (de 1 a " + maximo + ").";
        }
        if (urna.buscarCandidato(numero) != null) {
            return "Já existe um candidato com o número " + formatarNumero(numero) + ".";
        }
        urna.cadastrarCandidato(new Candidato(nome, numero, partido));
        return null;
    }

    public static String formatarNumero(int numero) {
        return String.format("%0" + DIGITOS + "d", numero);
    }

    // ------------------------------------------------------ boletim

    /**
     * Chama o emitirBoletimDeUrna() original (que imprime no console) e captura
     * o texto, para a interface poder exibi-lo numa janela. O código do colega
     * não precisa ser alterado.
     */
    public String gerarBoletim() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, "UTF-8"));
            urna.emitirBoletimDeUrna();
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        } finally {
            System.setOut(original);
        }
        String texto;
        try {
            texto = buffer.toString("UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
        System.out.print(texto); // mantém a saída no console também
        return texto;
    }

    private void limpar() {
        digitos.setLength(0);
        votoEmBranco = false;
    }
}