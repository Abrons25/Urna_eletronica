/*
 * Arquivo: UrnaControlador.java
 * Descricao: Controlador MVC que gerencia o fluxo da votacao entre a interface e o modelo.
 */
package controller;

import model.Candidato;
import model.Eleitor;
import model.Urna;

/**
 * Fornece interface uniforme para a camada de apresentacao acessar a camada de negocio.
 */
public class UrnaControlador {

    public static final String SENHA_MESARIO = "99999";
    public static final int QUANTIDADE_DIGITOS_CANDIDATO = 2;
    public static final int QUANTIDADE_DIGITOS_SENHA = 5;

    public static final int ETAPA_AGUARDANDO_INICIO = 0;
    public static final int ETAPA_AGUARDANDO_ELEITOR = 1;
    public static final int ETAPA_VOTANDO_GOVERNADOR = 2;
    public static final int ETAPA_VOTANDO_PRESIDENTE = 3;
    public static final int ETAPA_ENCERRADA = 4;

    public static final String RESULTADO_INICIOU = "INICIOU";
    public static final String RESULTADO_SENHA_INVALIDA = "SENHA_INVALIDA";
    public static final String RESULTADO_PROXIMO_CARGO = "PROXIMO_CARGO";
    public static final String RESULTADO_VOTO_FINALIZADO = "VOTO_FINALIZADO";
    public static final String RESULTADO_ENCERRADA = "ENCERRADA";
    public static final String RESULTADO_INCOMPLETO = "INCOMPLETO";
    public static final String RESULTADO_NENHUM = "NENHUM";

    private Urna urna;
    private Eleitor eleitorAtual;
    private int etapaAtual;
    private String digitosInformados;
    private boolean votoEmBranco;
    private int votoGovernadorTemporario;

    public UrnaControlador(Urna urna) {
        this.urna = urna;
        this.eleitorAtual = null;
        this.etapaAtual = ETAPA_AGUARDANDO_INICIO;
        this.digitosInformados = "";
        this.votoEmBranco = false;
        this.votoGovernadorTemporario = 0;
    }

    public String liberarEleitor(String titulo) {
        if (etapaAtual != ETAPA_AGUARDANDO_ELEITOR) {
            return "A urna nao esta liberada para receber eleitores no momento.";
        }

        String tituloLimpo = titulo.trim();
        if (tituloLimpo.isEmpty()) {
            return "Digite o numero do titulo de eleitor.";
        }

        Eleitor eleitor = urna.buscarEleitor(tituloLimpo);
        if (eleitor == null) {
            return "Eleitor nao encontrado. Cadastre primeiro antes de votar.";
        }
        if (eleitor.isJaVotou()) {
            return "O eleitor " + eleitor.getNome() + " ja votou nesta eleicao.";
        }

        this.eleitorAtual = eleitor;
        this.etapaAtual = ETAPA_VOTANDO_GOVERNADOR;
        corrigirVoto();
        return null;
    }

    public void digitarNumero(int digito) {
        if (etapaAtual == ETAPA_ENCERRADA) {
            return;
        }

        if (etapaAtual == ETAPA_AGUARDANDO_INICIO || etapaAtual == ETAPA_AGUARDANDO_ELEITOR) {
            if (digitosInformados.length() < QUANTIDADE_DIGITOS_SENHA) {
                digitosInformados += digito;
            }
            return;
        }

        if (!votoEmBranco && digitosInformados.length() < QUANTIDADE_DIGITOS_CANDIDATO) {
            digitosInformados += digito;
        }
    }

    public void selecionarBranco() {
        if (etapaAtual == ETAPA_VOTANDO_GOVERNADOR || etapaAtual == ETAPA_VOTANDO_PRESIDENTE) {
            digitosInformados = "";
            votoEmBranco = true;
        }
    }

    public void corrigirVoto() {
        digitosInformados = "";
        votoEmBranco = false;
    }

    public String confirmarAcao() {
        if (etapaAtual == ETAPA_AGUARDANDO_INICIO) {
            if (SENHA_MESARIO.equals(digitosInformados)) {
                etapaAtual = ETAPA_AGUARDANDO_ELEITOR;
                corrigirVoto();
                urna.sincronizarComBanco();
                return RESULTADO_INICIOU;
            }
            corrigirVoto();
            return RESULTADO_SENHA_INVALIDA;
        }

        if (etapaAtual == ETAPA_AGUARDANDO_ELEITOR) {
            if (SENHA_MESARIO.equals(digitosInformados)) {
                etapaAtual = ETAPA_ENCERRADA;
                corrigirVoto();
                urna.sincronizarComBanco();
                return RESULTADO_ENCERRADA;
            }
            if (!digitosInformados.isEmpty()) {
                corrigirVoto();
                return RESULTADO_SENHA_INVALIDA;
            }
            return RESULTADO_NENHUM;
        }

        if (etapaAtual == ETAPA_VOTANDO_GOVERNADOR) {
            if (!votoEmBranco && digitosInformados.length() < QUANTIDADE_DIGITOS_CANDIDATO) {
                return RESULTADO_INCOMPLETO;
            }
            votoGovernadorTemporario = converterNumeroVoto();
            etapaAtual = ETAPA_VOTANDO_PRESIDENTE;
            corrigirVoto();
            return RESULTADO_PROXIMO_CARGO;
        }

        if (etapaAtual == ETAPA_VOTANDO_PRESIDENTE) {
            if (!votoEmBranco && digitosInformados.length() < QUANTIDADE_DIGITOS_CANDIDATO) {
                return RESULTADO_INCOMPLETO;
            }
            int votoPresidente = converterNumeroVoto();
            urna.registrarVotoCompleto(eleitorAtual.getTitulo(), votoGovernadorTemporario, votoPresidente);
            eleitorAtual = null;
            etapaAtual = ETAPA_AGUARDANDO_ELEITOR;
            corrigirVoto();
            return RESULTADO_VOTO_FINALIZADO;
        }

        return RESULTADO_NENHUM;
    }

    public String cadastrarEleitor(String nome, String titulo) {
        String nomeLimpo = nome.trim();
        String tituloLimpo = titulo.trim();

        if (nomeLimpo.isEmpty() || tituloLimpo.isEmpty()) {
            return "Preencha o nome e o numero do titulo.";
        }
        if (urna.buscarEleitor(tituloLimpo) != null) {
            return "Ja existe um eleitor cadastrado com esse titulo.";
        }

        urna.cadastrarEleitor(new Eleitor(nomeLimpo, tituloLimpo));
        urna.sincronizarComBanco();
        return null;
    }

    public String cadastrarCandidato(String nome, String numeroTexto, String partido, String cargo) {
        String nomeLimpo = nome.trim();
        String numeroLimpo = numeroTexto.trim();
        String partidoLimpo = partido.trim();

        if (nomeLimpo.isEmpty() || numeroLimpo.isEmpty() || partidoLimpo.isEmpty()) {
            return "Preencha todos os campos do candidato.";
        }

        int numero;
        try {
            numero = Integer.parseInt(numeroLimpo);
        } catch (NumberFormatException excecao) {
            return "O numero do candidato deve conter apenas digitos.";
        }

        if (numero < 10 || numero > 99) {
            return "Digite um numero de 2 digitos entre 10 e 99.";
        }
        if (urna.buscarCandidato(cargo, numero) != null) {
            return "Ja existe um candidato para " + cargo + " com o numero " + numero + ".";
        }

        urna.cadastrarCandidato(new Candidato(nomeLimpo, numero, partidoLimpo, cargo));
        urna.sincronizarComBanco();
        return null;
    }

    public Candidato obterCandidatoAtual() {
        String cargo = obterCargoAtual();
        if (cargo == null || votoEmBranco || digitosInformados.length() < QUANTIDADE_DIGITOS_CANDIDATO) {
            return null;
        }
        int numero = Integer.parseInt(digitosInformados);
        return urna.buscarCandidato(cargo, numero);
    }

    public String obterCargoAtual() {
        if (etapaAtual == ETAPA_VOTANDO_GOVERNADOR) {
            return Urna.CARGO_GOVERNADOR;
        }
        if (etapaAtual == ETAPA_VOTANDO_PRESIDENTE) {
            return Urna.CARGO_PRESIDENTE;
        }
        return null;
    }

    public String obterColinhaCandidatos() {
        return urna.listarCandidatos();
    }

    public String gerarRelatorioInicial() {
        return urna.gerarRelatorioEleicao("RELATORIO INICIAL (ZERESIMA)");
    }

    public String gerarRelatorioFinal() {
        return urna.gerarRelatorioEleicao("RELATORIO FINAL DA ELEICAO");
    }

    public int getEtapaAtual() {
        return etapaAtual;
    }

    public Eleitor getEleitorAtual() {
        return eleitorAtual;
    }

    public String getDigitosInformados() {
        return digitosInformados;
    }

    public boolean isVotoEmBranco() {
        return votoEmBranco;
    }

    private int converterNumeroVoto() {
        if (votoEmBranco) {
            return 0;
        }
        int numero = Integer.parseInt(digitosInformados);
        if (numero == 0) {
            return -1;
        }
        return numero;
    }
}