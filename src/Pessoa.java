import java.util.ArrayList;
import java.util.List;

public class Pessoa {
    private final String nome;
    private final List<Pessoa> filhos = new ArrayList<>();
    private Pessoa ascendente;

    Pessoa(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public Pessoa getAscendente() {
        return ascendente;
    }

    public List<Pessoa> getFilhos() {
        return List.copyOf(filhos);
    }

    public boolean ehRaiz() {
        return ascendente == null;
    }

    void adicionarFilho(Pessoa filho) {
        if (!filho.ehRaiz()) {
            throw new IllegalArgumentException(filho.nome + " ja possui um ascendente.");
        }
        for (Pessoa pessoa = this; pessoa != null; pessoa = pessoa.ascendente) {
            if (pessoa == filho) {
                throw new IllegalArgumentException("A relacao forma um ciclo com " + filho.nome + ".");
            }
        }

        filhos.add(filho);
        filho.ascendente = this;
    }
}
