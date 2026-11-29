import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Decide qual imagem cada candidato usa e FIXA essa escolha.
 *
 * Ordem de preferência:
 *   1) foto real em  fotos/<numero>.png | .jpg | .jpeg   (opcional)
 *   2) bonequinho feio sorteado pelo AvatarProvider de fallback
 *
 * O cache usa a própria instância de Candidato como chave (Candidato não
 * sobrescreve equals/hashCode, então a chave é a identidade do objeto).
 * Assim o sorteio acontece uma única vez por candidato, e se um candidato
 * for recadastrado com o mesmo número, ele ganha um rosto novo.
 */
public class SeletorImagemCandidato implements AvatarProvider {

    private static final String PASTA_FOTOS = "fotos";
    private static final String[] EXTENSOES = {"png", "jpg", "jpeg"};

    private final AvatarProvider fallback;
    private final Map<Candidato, Image> cache = new HashMap<>();

    public SeletorImagemCandidato(AvatarProvider fallback) {
        this.fallback = fallback;
    }

    public SeletorImagemCandidato() {
        this(new GeradorBonecoFeio());
    }

    @Override
    public Image obterAvatar(Candidato candidato) {
        Image img = cache.get(candidato);
        if (img == null) {
            img = carregarFoto(candidato.getNumero());
            if (img == null) {
                img = fallback.obterAvatar(candidato);
            }
            cache.put(candidato, img);
        }
        return img;
    }

    private Image carregarFoto(int numero) {
        for (String ext : EXTENSOES) {
            File arquivo = new File(PASTA_FOTOS, numero + "." + ext);
            if (arquivo.isFile()) {
                try {
                    Image img = ImageIO.read(arquivo);
                    if (img != null) {
                        return img;
                    }
                } catch (IOException e) {
                    // arquivo ilegível: tenta a próxima extensão / cai no fallback
                }
            }
        }
        return null;
    }
}
