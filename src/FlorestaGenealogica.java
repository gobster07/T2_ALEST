import java.util.ArrayList;
import java.util.List;

public class FlorestaGenealogica {
    private final List<Arvore> raizes = new ArrayList<>();

    public void adicionarRelacao(String nomeAscendente, String nomeFilho) {
        if (nomeAscendente == null || nomeAscendente.isBlank()
                || nomeFilho == null || nomeFilho.isBlank()) {
            throw new IllegalArgumentException("Os nomes nao podem ser vazios.");
        }
        if (nomeAscendente.equals(nomeFilho)) {
            throw new IllegalArgumentException("Uma pessoa nao pode ser ascendente de si mesma.");
        }

        Arvore ascendente = encontrarOuCriar(nomeAscendente);
        Arvore filho = encontrarOuCriar(nomeFilho);
        ascendente.adicionarFilho(filho);

        if (ascendente.ehRaiz() && !raizes.contains(ascendente)) {
            raizes.add(ascendente);
        }
        raizes.remove(filho);
    }

    public List<Arvore> getRaizes() {
        return new ArrayList<>(raizes);
    }

    public boolean ehAncestral(String ancestral, String descendente) {
        Arvore pessoaAncestral = buscar(ancestral);
        Arvore pessoaDescendente = buscar(descendente);
        if (pessoaAncestral == null || pessoaDescendente == null) {
            return false;
        }

        Arvore atual = pessoaDescendente.getAscendente();
        while (atual != null) {
            if (atual == pessoaAncestral) {
                return true;
            }
            atual = atual.getAscendente();
        }
        return false;
    }

    public boolean saoIrmaos(String pessoa1, String pessoa2) {
        Arvore primeira = buscar(pessoa1);
        Arvore segunda = buscar(pessoa2);
        if (primeira == null || segunda == null || primeira == segunda) {
            return false;
        }

        return primeira.getAscendente() != null && primeira.getAscendente().equals(segunda.getAscendente());
    }

    public boolean saoPrimos(String pessoa1, String pessoa2) {
        Arvore primeira = buscar(pessoa1);
        Arvore segunda = buscar(pessoa2);
        if (primeira == null || segunda == null || primeira == segunda) {
            return false;
        }

        Arvore paiPrimeira = primeira.getAscendente();
        Arvore paiSegunda = segunda.getAscendente();
        if (paiPrimeira == null || paiSegunda == null || paiPrimeira == paiSegunda) {
            return false;
        }

        return paiPrimeira.getAscendente() != null && paiPrimeira.getAscendente().equals(paiSegunda.getAscendente());
    }

    public String ancestralComumMaisProximo(String pessoa1, String pessoa2) {
        Arvore primeira = buscar(pessoa1);
        Arvore segunda = buscar(pessoa2);
        if (primeira == null || segunda == null) {
            return "nenhum";
        }

        Arvore ancestralPrimeira = primeira;
        while (ancestralPrimeira != null) {
            Arvore ancestralSegunda = segunda;
            while (ancestralSegunda != null) {
                if (ancestralPrimeira == ancestralSegunda) {
                    return ancestralPrimeira.getNome();
                }
                ancestralSegunda = ancestralSegunda.getAscendente();
            }
            ancestralPrimeira = ancestralPrimeira.getAscendente();
        }
        return "nenhum";
    }

    public Arvore buscar(String nome) {
        for (Arvore raiz : raizes) {
            Arvore encontrada = buscarPreOrdem(raiz, nome);
            if (encontrada != null) {
                return encontrada;
            }
        }
        return null;
    }

    private Arvore buscarPreOrdem(Arvore pessoa, String nome) {
        if (pessoa.getNome().equals(nome)) {
            return pessoa;
        }
        for (Arvore filho : pessoa.getFilhos()) {
            Arvore encontrada = buscarPreOrdem(filho, nome);
            if (encontrada != null) {
                return encontrada;
            }
        }
        return null;
    }

    private Arvore encontrarOuCriar(String nome) {
        Arvore pessoa = buscar(nome);
        if (pessoa == null) {
            pessoa = new Arvore(nome);
        }
        return pessoa;
    }
}
