/*
 * Arquivo: Urna.java
 * Descricao: Classe de negocio responsavel por gerenciar candidatos, eleitores, votos e relatorios.
 */
package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centraliza todas as regras de negocio da urna eletronica para dois cargos.
 */
public class Urna {

    public static final String CARGO_GOVERNADOR = "GOVERNADOR";
    public static final String CARGO_PRESIDENTE = "PRESIDENTE";

    private Map<String, Candidato> candidatos;
    private Map<String, Eleitor> eleitores;
    private int votosBrancosGovernador;
    private int votosNulosGovernador;
    private int votosBrancosPresidente;
    private int votosNulosPresidente;
    private BancoFirebase bancoFirebase;

    public Urna(BancoFirebase bancoFirebase) {
        this.candidatos = new HashMap<>();
        this.eleitores = new HashMap<>();
        this.votosBrancosGovernador = 0;
        this.votosNulosGovernador = 0;
        this.votosBrancosPresidente = 0;
        this.votosNulosPresidente = 0;
        this.bancoFirebase = bancoFirebase;
    }

    public void cadastrarCandidato(Candidato candidato) {
        String chave = gerarChaveCandidato(candidato.getCargo(), candidato.getNumero());
        candidatos.put(chave, candidato);
    }

    public void cadastrarEleitor(Eleitor eleitor) {
        eleitores.put(eleitor.getTitulo(), eleitor);
    }

    public Candidato buscarCandidato(String cargo, int numero) {
        return candidatos.get(gerarChaveCandidato(cargo, numero));
    }

    public Eleitor buscarEleitor(String titulo) {
        return eleitores.get(titulo);
    }

    public boolean registrarVotoCompleto(String tituloEleitor, int numeroGovernador, int numeroPresidente) {
        Eleitor eleitor = eleitores.get(tituloEleitor);
        if (eleitor == null || eleitor.isJaVotou()) {
            return false;
        }

        String descricaoGovernador = computarVotoPorCargo(CARGO_GOVERNADOR, numeroGovernador);
        String descricaoPresidente = computarVotoPorCargo(CARGO_PRESIDENTE, numeroPresidente);

        eleitor.registrarVoto();
        bancoFirebase.registrarLogVoto(tituloEleitor, descricaoGovernador, descricaoPresidente);
        sincronizarComBanco();
        return true;
    }

    public void sincronizarComBanco() {
        bancoFirebase.salvarEstadoUrna(
                candidatos.values(),
                eleitores.values(),
                votosBrancosGovernador,
                votosNulosGovernador,
                votosBrancosPresidente,
                votosNulosPresidente
        );
    }

    public String listarCandidatos() {
        StringBuilder texto = new StringBuilder();
        texto.append("=== COLINHA DE CANDIDATOS ===\n\n");

        texto.append("--- GOVERNADOR ---\n");
        for (Candidato candidato : obterCandidatosPorCargo(CARGO_GOVERNADOR)) {
            texto.append(candidato.getNumero())
                    .append(" - ")
                    .append(candidato.getNome())
                    .append(" (")
                    .append(candidato.getPartido())
                    .append(")\n");
        }

        texto.append("\n--- PRESIDENTE ---\n");
        for (Candidato candidato : obterCandidatosPorCargo(CARGO_PRESIDENTE)) {
            texto.append(candidato.getNumero())
                    .append(" - ")
                    .append(candidato.getNome())
                    .append(" (")
                    .append(candidato.getPartido())
                    .append(")\n");
        }

        return texto.toString();
    }

    public String gerarRelatorioEleicao(String tituloRelatorio) {
        StringBuilder relatorio = new StringBuilder();
        relatorio.append("===========================================\n");
        relatorio.append("  ").append(tituloRelatorio).append("\n");
        relatorio.append("===========================================\n\n");

        relatorio.append(montarSecaoCargo(CARGO_GOVERNADOR, votosBrancosGovernador, votosNulosGovernador));
        relatorio.append("\n-------------------------------------------\n\n");
        relatorio.append(montarSecaoCargo(CARGO_PRESIDENTE, votosBrancosPresidente, votosNulosPresidente));

        return relatorio.toString();
    }

    private String computarVotoPorCargo(String cargo, int numeroVoto) {
        if (numeroVoto == 0) {
            if (CARGO_GOVERNADOR.equals(cargo)) {
                votosBrancosGovernador++;
            } else {
                votosBrancosPresidente++;
            }
            return "BRANCO";
        }

        Candidato candidato = buscarCandidato(cargo, numeroVoto);
        if (candidato != null) {
            candidato.adicionarVoto();
            return candidato.getNome() + " (" + candidato.getNumero() + ")";
        }

        if (CARGO_GOVERNADOR.equals(cargo)) {
            votosNulosGovernador++;
        } else {
            votosNulosPresidente++;
        }
        return "NULO";
    }

    private String montarSecaoCargo(String cargo, int votosBrancos, int votosNulos) {
        List<Candidato> listaCargo = obterCandidatosPorCargo(cargo);
        int totalVotos = votosBrancos + votosNulos;

        for (Candidato candidato : listaCargo) {
            totalVotos += candidato.getVotos();
        }

        StringBuilder secao = new StringBuilder();
        secao.append("CARGO: ").append(cargo).append("\n\n");

        for (Candidato candidato : listaCargo) {
            long percentual = calcularPercentual(candidato.getVotos(), totalVotos);
            secao.append(candidato.getNome())
                    .append(" (")
                    .append(candidato.getNumero())
                    .append("): ")
                    .append(percentual)
                    .append("% (")
                    .append(candidato.getVotos())
                    .append(" votos)\n");
        }

        long percentualBrancos = calcularPercentual(votosBrancos, totalVotos);
        long percentualNulos = calcularPercentual(votosNulos, totalVotos);

        secao.append("Votos Brancos: ")
                .append(percentualBrancos)
                .append("% (")
                .append(votosBrancos)
                .append(" votos)\n");
        secao.append("Votos Nulos: ")
                .append(percentualNulos)
                .append("% (")
                .append(votosNulos)
                .append(" votos)\n");

        return secao.toString();
    }

    private long calcularPercentual(int votos, int totalVotos) {
        if (totalVotos == 0) {
            return 0;
        }
        return Math.round((votos * 100.0) / totalVotos);
    }

    private List<Candidato> obterCandidatosPorCargo(String cargo) {
        List<Candidato> resultado = new ArrayList<>();
        for (Candidato candidato : candidatos.values()) {
            if (candidato.getCargo().equalsIgnoreCase(cargo)) {
                resultado.add(candidato);
            }
        }
        return resultado;
    }

    private String gerarChaveCandidato(String cargo, int numero) {
        return cargo.toUpperCase() + "-" + numero;
    }
}