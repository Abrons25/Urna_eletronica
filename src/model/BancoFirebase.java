/*
 * Arquivo: BancoFirebase.java
 * Descricao: Classe responsavel por salvar os dados da eleicao no banco NoSQL Firebase.
 */
package model;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collection;

/**
 * Realiza comunicacao com o Firebase Realtime Database via requisicoes HTTP em JSON.
 */
public class BancoFirebase {

    private String urlBanco;
    private HttpClient clienteHttp;

    public BancoFirebase(String urlBanco) {
        this.urlBanco = urlBanco;
        this.clienteHttp = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .build();
    }

    public void salvarEstadoUrna(
            Collection<Candidato> candidatos,
            Collection<Eleitor> eleitores,
            int votosBrancosGovernador,
            int votosNulosGovernador,
            int votosBrancosPresidente,
            int votosNulosPresidente) {

        if (!possuiUrlValida()) {
            return;
        }

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"resumo\":{");
        json.append("\"votosBrancosGovernador\":").append(votosBrancosGovernador).append(",");
        json.append("\"votosNulosGovernador\":").append(votosNulosGovernador).append(",");
        json.append("\"votosBrancosPresidente\":").append(votosBrancosPresidente).append(",");
        json.append("\"votosNulosPresidente\":").append(votosNulosPresidente);
        json.append("},");

        json.append("\"candidatos\":{");
        int indiceCandidato = 0;
        for (Candidato candidato : candidatos) {
            if (indiceCandidato > 0) {
                json.append(",");
            }
            String chave = candidato.getCargo() + "_" + candidato.getNumero();
            json.append("\"").append(escaparTextoJson(chave)).append("\":{");
            json.append("\"nome\":\"").append(escaparTextoJson(candidato.getNome())).append("\",");
            json.append("\"numero\":").append(candidato.getNumero()).append(",");
            json.append("\"partido\":\"").append(escaparTextoJson(candidato.getPartido())).append("\",");
            json.append("\"cargo\":\"").append(escaparTextoJson(candidato.getCargo())).append("\",");
            json.append("\"votos\":").append(candidato.getVotos());
            json.append("}");
            indiceCandidato++;
        }
        json.append("},");

        json.append("\"eleitores\":{");
        int indiceEleitor = 0;
        for (Eleitor eleitor : eleitores) {
            if (indiceEleitor > 0) {
                json.append(",");
            }
            json.append("\"").append(escaparTextoJson(eleitor.getTitulo())).append("\":{");
            json.append("\"nome\":\"").append(escaparTextoJson(eleitor.getNome())).append("\",");
            json.append("\"jaVotou\":").append(eleitor.isJaVotou());
            json.append("}");
            indiceEleitor++;
        }
        json.append("}");
        json.append("}");

        enviarRequisicao("PUT", "urna.json", json.toString());
    }

    public void registrarLogVoto(String tituloEleitor, String votoGovernador, String votoPresidente) {
        if (!possuiUrlValida()) {
            return;
        }

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"tituloEleitor\":\"").append(escaparTextoJson(tituloEleitor)).append("\",");
        json.append("\"governador\":\"").append(escaparTextoJson(votoGovernador)).append("\",");
        json.append("\"presidente\":\"").append(escaparTextoJson(votoPresidente)).append("\",");
        json.append("\"dataHora\":\"").append(LocalDateTime.now()).append("\"");
        json.append("}");

        enviarRequisicao("POST", "votos.json", json.toString());
    }

    private boolean possuiUrlValida() {
        return urlBanco != null && urlBanco.startsWith("https://");
    }

    private void enviarRequisicao(String metodoHttp, String caminho, String corpoJson) {
        try {
            String enderecoBase = urlBanco.endsWith("/") ? urlBanco : urlBanco + "/";
            HttpRequest requisicao = HttpRequest.newBuilder()
                    .uri(URI.create(enderecoBase + caminho))
                    .timeout(Duration.ofSeconds(4))
                    .header("Content-Type", "application/json")
                    .method(metodoHttp, HttpRequest.BodyPublishers.ofString(corpoJson))
                    .build();

            HttpResponse<String> resposta = clienteHttp.send(requisicao, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() >= 200 && resposta.statusCode() < 300) {
                System.out.println("Firebase atualizado com sucesso (" + caminho + ").");
            } else {
                System.out.println("Aviso Firebase (codigo " + resposta.statusCode() + "): " + resposta.body());
            }
        } catch (Exception excecao) {
            System.out.println("Aviso: nao foi possivel conectar ao Firebase agora (" + excecao.getMessage() + ").");
        }
    }

    private String escaparTextoJson(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}