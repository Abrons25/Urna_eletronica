import java.util.HashMap;
import java.util.Map;

public class Urna {
    private Map<Integer, Candidato> candidatos;
    private Map<String, Eleitor> eleitores;
    private int votosBrancos;
    private int votosNulos;

    public Urna() {
        this.candidatos = new HashMap<>();
        this.eleitores = new HashMap<>();
        this.votosBrancos = 0;
        this.votosNulos = 0;
    }

    public void cadastrarCandidato(Candidato candidato) {
        candidatos.put(candidato.getNumero(), candidato);
    }

    public void cadastrarEleitor(Eleitor eleitor) {
        eleitores.put(eleitor.getTitulo(), eleitor);
    }

    public Eleitor buscarEleitor(String titulo) {
        return eleitores.get(titulo);
    }

    public Candidato buscarCandidato(int numero) {
        return candidatos.get(numero);
    }

    public boolean votar(String tituloEleitor, int numeroCandidato) {
        Eleitor eleitor = eleitores.get(tituloEleitor);

        if (eleitor == null) {
            System.out.println("Erro: Eleitor não cadastrado.");
            return false;
        }
        if (eleitor.isJaVotou()) {
            System.out.println("Erro: Este eleitor já votou.");
            return false;
        }

        if (numeroCandidato == 0) {
            votosBrancos++;
            System.out.println("Voto em BRANCO registrado.");
        } else {
            Candidato candidato = candidatos.get(numeroCandidato);
            if (candidato != null) {
                candidato.adicionarVoto();
                System.out.println("Voto registrado para " + candidato.getNome());
            } else {
                votosNulos++;
                System.out.println("Número inválido. Voto NULO registrado.");
            }
        }

        eleitor.registrarVoto();
        return true;
    }


    public String listarCandidatos() {
        String lista = "=== COLINHA DE CANDIDATOS ===\n\n";
        for (Candidato c : candidatos.values()) {
            lista += c.getNumero() + " - " + c.getNome() + " (" + c.getPartido() + ")\n";
        }
        return lista;
    }

    public String gerarTextoBoletim() {
        String texto = "=== BOLETIM DE URNA ===\n\n";
        for (Candidato c : candidatos.values()) {
            texto += c.getNome() + " (" + c.getPartido() + ") - Votos: " + c.getVotos() + "\n";
        }
        texto += "\nVotos Brancos: " + votosBrancos + "\n";
        texto += "Votos Nulos: " + votosNulos;
        return texto;
    }

    public void emitirBoletimDeUrna() {
        System.out.println("\n" + gerarTextoBoletim() + "\n");
    }
}