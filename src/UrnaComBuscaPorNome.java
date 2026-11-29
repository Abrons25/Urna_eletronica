import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Urna que, além de tudo o que a Urna original faz, sabe procurar eleitores
 * pelo NOME. É uma herança simples: a classe do colega fica intacta.
 *
 * A busca ignora maiúsculas/minúsculas, acentos e espaços sobrando
 * ("joao  silva" encontra "João Silva"). Como pode haver homônimos,
 * a busca devolve uma lista.
 */
public class UrnaComBuscaPorNome extends Urna {

    private final Map<String, List<Eleitor>> eleitoresPorNome = new HashMap<>();

    @Override
    public void cadastrarEleitor(Eleitor eleitor) {
        // se o título já existia, o eleitor antigo é substituído: tira do índice de nomes
        Eleitor antigo = buscarEleitor(eleitor.getTitulo());
        if (antigo != null) {
            List<Eleitor> lista = eleitoresPorNome.get(normalizar(antigo.getNome()));
            if (lista != null) {
                lista.remove(antigo);
            }
        }
        super.cadastrarEleitor(eleitor);
        eleitoresPorNome.computeIfAbsent(normalizar(eleitor.getNome()), k -> new ArrayList<>()).add(eleitor);
    }

    public List<Eleitor> buscarEleitoresPorNome(String nome) {
        List<Eleitor> lista = eleitoresPorNome.get(normalizar(nome));
        if (lista == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(lista);
    }

    private static String normalizar(String texto) {
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
