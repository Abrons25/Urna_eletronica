import java.awt.Image;

/**
 * Contrato: qualquer classe capaz de fornecer uma imagem para um candidato.
 * Permite trocar a origem (foto em arquivo, gerador de bonequinho, etc.)
 * sem mexer na tela.
 */
public interface AvatarProvider {
    Image obterAvatar(Candidato candidato);
}
