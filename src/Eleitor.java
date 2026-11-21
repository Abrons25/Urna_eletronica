public class Eleitor extends Pessoa {
    private String titulo;
    private boolean Votou;

    public Eleitor(String nome, String titulo) {
        super(nome);
        this.titulo = titulo;
        this.Votou = false;
    }

    public String getTitulo() {
        return titulo;
    }

    public boolean isJaVotou() {
        return Votou;
    }

    public void registrarVoto() {
        this.Votou = true;
    }
}