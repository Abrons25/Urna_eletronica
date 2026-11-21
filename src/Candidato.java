public class Candidato extends Pessoa {
    private int numero;
    private String partido;
    private int votos;

    public Candidato(String nome, int numero, String partido) {
        super(nome);
        this.numero = numero;
        this.partido = partido;
        this.votos = 0;
    }

    public int getNumero() {
        return numero;
    }

    public String getPartido() {
        return partido;
    }

    public int getVotos() {
        return votos;
    }

    public void adicionarVoto() {
        this.votos++;
    }
}