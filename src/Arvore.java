import java.util.ArrayList;
import java.util.List;

public class Arvore {
    private final String nome;
    private final List<Arvore> filhos = new ArrayList<>();
    private Arvore ascendente;

    public Arvore(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome nao pode ser vazio.");
        }
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public Arvore getAscendente() {
        return ascendente;
    }

    public List<Arvore> getFilhos() {
        return List.copyOf(filhos);
    }

    public boolean ehRaiz() {
        return ascendente == null;
    }

    void adicionarFilho(Arvore filho) {
        inserirFilho(filhos.size(), filho);
    }

    void inserirFilho(int indice, Arvore filho) {
        if (indice < 0 || indice > filhos.size()) {
            return;
        }
        if (filho == null) {
            throw new IllegalArgumentException("O filho nao pode ser nulo.");
        }
        if (!filho.ehRaiz()) {
            throw new IllegalArgumentException(filho.nome + " ja possui um ascendente.");
        }
        for (Arvore pessoa = this; pessoa != null; pessoa = pessoa.ascendente) {
            if (pessoa == filho) {
                throw new IllegalArgumentException("A relacao forma um ciclo com " + filho.nome + ".");
            }
        }
        filhos.add(indice, filho);
        filho.ascendente = this;
    }

    Arvore removerFilho(int indice) {
        if (indice < 0 || indice >= filhos.size()) {
            return null;
        }
        Arvore removido = filhos.remove(indice);
        removido.ascendente = null;
        return removido;
    }

    public Arvore getFilho(int indice) {
        if (indice < 0 || indice >= filhos.size()) {
            return null;
        }
        return filhos.get(indice);
    }

    public int quantidadeFilhos() {
        return filhos.size();
    }

    public int tamanho() {
        int total = 1;
        for (Arvore filho : filhos) {
            total += filho.tamanho();
        }
        return total;
    }

    // A altura de uma folha e zero.
    public int altura() {
        int altura = 0;
        for (Arvore filho : filhos) {
            altura = Math.max(altura, filho.altura() + 1);
        }
        return altura;
    }
}
