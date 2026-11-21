import java.util.ArrayList;
import java.util.List;

public class FlorestaGenealogica {
    private final List<Pessoa> raizes = new ArrayList<>();

    public void adicionarRelacao(String nomeAscendente, String nomeFilho) {
        if (nomeAscendente.equals(nomeFilho)) {
            throw new IllegalArgumentException("Uma pessoa nao pode ser ascendente de si mesma.");
        }

        Pessoa ascendente = encontrarOuCriar(nomeAscendente);
        Pessoa filho = encontrarOuCriar(nomeFilho);
        ascendente.adicionarFilho(filho);

        if (ascendente.ehRaiz() && !raizes.contains(ascendente)) {
            raizes.add(ascendente);
        }
        // Ao receber um pai, o filho deixa de ser uma raiz da floresta.
        raizes.remove(filho);
    }

    public List<Pessoa> getRaizes() {
        return new ArrayList<>(raizes);
    }

    public boolean ehAncestral(String ancestral, String descendente) {
        Pessoa pessoaAncestral = buscar(ancestral);
        Pessoa pessoaDescendente = buscar(descendente);
        if (pessoaAncestral == null || pessoaDescendente == null) {
            return false;
        }

        Pessoa atual = pessoaDescendente.getAscendente();
        while (atual != null) {
            if (atual == pessoaAncestral) {
                return true;
            }
            atual = atual.getAscendente();
        }
        return false;
    }

    public boolean saoIrmaos(String pessoa1, String pessoa2) {
        Pessoa primeira = buscar(pessoa1);
        Pessoa segunda = buscar(pessoa2);
        if (primeira == null || segunda == null || primeira == segunda) {
            return false;
        }

        return primeira.getAscendente() != null && primeira.getAscendente().equals(segunda.getAscendente());
    }

    public boolean saoPrimos(String pessoa1, String pessoa2) {
        Pessoa primeira = buscar(pessoa1);
        Pessoa segunda = buscar(pessoa2);
        if (primeira == null || segunda == null || primeira == segunda) {
            return false;
        }

        Pessoa paiPrimeira = primeira.getAscendente();
        Pessoa paiSegunda = segunda.getAscendente();
        if (paiPrimeira == null || paiSegunda == null || paiPrimeira == paiSegunda) {
            return false;
        }

        return paiPrimeira.getAscendente() != null && paiPrimeira.getAscendente().equals(paiSegunda.getAscendente());
    }

    public String ancestralComumMaisProximo(String pessoa1, String pessoa2) {
        Pessoa primeira = buscar(pessoa1);
        Pessoa segunda = buscar(pessoa2);
        if (primeira == null || segunda == null) {
            return "nenhum";
        }

        // Inclui a propria pessoa quando ela pertence ao caminho da outra.
        Pessoa ancestralPrimeira = primeira;
        while (ancestralPrimeira != null) {
            Pessoa ancestralSegunda = segunda;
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

    public Pessoa buscar(String nome) {
        for (Pessoa raiz : raizes) {
            Pessoa encontrada = buscarPreOrdem(raiz, nome);
            if (encontrada != null) {
                return encontrada;
            }
        }
        return null;
    }

    private Pessoa buscarPreOrdem(Pessoa pessoa, String nome) {
        // Pre-ordem: visita o no atual antes de visitar seus filhos.
        if (pessoa.getNome().equals(nome)) {
            return pessoa;
        }
        for (Pessoa filho : pessoa.getFilhos()) {
            Pessoa encontrada = buscarPreOrdem(filho, nome);
            if (encontrada != null) {
                return encontrada;
            }
        }
        return null;
    }

    private Pessoa encontrarOuCriar(String nome) {
        Pessoa pessoa = buscar(nome);
        if (pessoa == null) {
            pessoa = new Pessoa(nome);
        }
        return pessoa;
    }
}
