import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class TestesProjeto {
    private static int passou;
    private static int falhou;
    interface Caso { void executar() throws Exception; }

    public static void main(String[] args) throws Exception {
        testar("arquivo real: 8 familias e 86 pessoas", () -> {
            FlorestaGenealogica f = new LeitorFamilias("familias.txt").ler();
            igual(8, f.getRaizes().size());
            int total = 0;
            for (Arvore raiz : f.getRaizes()) total += contar(raiz);
            igual(86, total);
            igual("Lyanna Stark", f.buscar("Jon Snow").getAscendente().getNome());
            igual("Jaime Lannister", f.buscar("Joffrey Baratheon").getAscendente().getNome());
        });
        testar("busca por conteudo da string e pessoa ausente", () -> {
            FlorestaGenealogica f = exemplo();
            igual("Neto A", f.buscar(new String("Neto A")).getNome());
            igual(null, f.buscar("Ausente"));
        });
        testar("ancestral direto, indireto e direcao inversa", () -> {
            FlorestaGenealogica f = exemplo();
            verdade(f.ehAncestral("Avo", "Neto A"));
            verdade(f.ehAncestral("Pai A", "Neto A"));
            verdade(!f.ehAncestral("Neto A", "Avo"));
            verdade(!f.ehAncestral("Avo", "Avo"));
            verdade(!f.ehAncestral("Ausente", "Neto A"));
        });
        testar("irmaos, mesma pessoa e ausentes", () -> {
            FlorestaGenealogica f = exemplo();
            verdade(f.saoIrmaos("Pai A", "Pai B"));
            verdade(!f.saoIrmaos("Pai A", "Pai A"));
            verdade(!f.saoIrmaos("Avo", "Pai A"));
            verdade(!f.saoIrmaos("Ausente", "Pai A"));
        });
        testar("primos e exclusao de irmaos", () -> {
            FlorestaGenealogica f = exemplo();
            verdade(f.saoPrimos("Neto A", "Neto B"));
            verdade(f.saoPrimos("Neto B", "Neto A"));
            verdade(!f.saoPrimos("Pai A", "Pai B"));
            verdade(!f.saoPrimos("Neto A", "Neto A"));
            verdade(!f.saoPrimos("Ausente", "Neto B"));
        });
        testar("ancestral comum, proprio ancestral e familias distintas", () -> {
            FlorestaGenealogica f = exemplo();
            f.adicionarRelacao("Outra raiz", "Outro filho");
            igual("Avo", f.ancestralComumMaisProximo("Neto A", "Neto B"));
            igual("Pai A", f.ancestralComumMaisProximo("Pai A", "Neto A"));
            igual("Neto A", f.ancestralComumMaisProximo("Neto A", "Neto A"));
            igual("nenhum", f.ancestralComumMaisProximo("Outro filho", "Neto A"));
            igual("nenhum", f.ancestralComumMaisProximo("Ausente", "Neto A"));
        });
        testar("relacoes fora de ordem unem arvores", () -> {
            FlorestaGenealogica f = new FlorestaGenealogica();
            f.adicionarRelacao("Pai", "Filho");
            Arvore pai = f.buscar("Pai");
            f.adicionarRelacao("Avo", "Pai");
            igual(1, f.getRaizes().size());
            verdade(pai == f.buscar("Pai"));
            igual(3, contar(f.getRaizes().get(0)));
        });
        testar("ciclo rejeitado sem modificar a floresta", () -> {
            FlorestaGenealogica f = exemplo();
            rejeita(IllegalArgumentException.class, () -> f.adicionarRelacao("Neto A", "Avo"));
            igual(5, contar(f.getRaizes().get(0)));
            verdade(f.buscar("Avo").ehRaiz());
        });
        testar("autoparentesco rejeitado", () -> {
            FlorestaGenealogica f = new FlorestaGenealogica();
            rejeita(IllegalArgumentException.class, () -> f.adicionarRelacao("A", "A"));
            igual(0, f.getRaizes().size());
        });
        testar("segundo pai e relacao repetida rejeitados", () -> {
            FlorestaGenealogica f = exemplo();
            rejeita(IllegalArgumentException.class, () -> f.adicionarRelacao("Pai B", "Neto A"));
            rejeita(IllegalArgumentException.class, () -> f.adicionarRelacao("Pai A", "Neto A"));
            igual("Pai A", f.buscar("Neto A").getAscendente().getNome());
        });
        testar("listas externas nao alteram a floresta", () -> {
            FlorestaGenealogica f = exemplo();
            f.getRaizes().clear();
            igual(1, f.getRaizes().size());
            rejeita(UnsupportedOperationException.class, () -> f.buscar("Avo").getFilhos().clear());
        });
        testar("leitura UTF-8 e nomes com espacos", () -> {
            FlorestaGenealogica f = ler("1\n\"Joao da Silva\" \"José da Silva\"\n\n");
            igual("Joao da Silva", f.buscar("José da Silva").getAscendente().getNome());
        });
        testar("zero relacoes", () -> igual(0, ler("0\n").getRaizes().size()));
        String[] invalidos = {"", "abc\n", "-1\n", "1\n", "0\n\"A\" \"B\"\n",
                "1\nA B\n", "1\n\"A\"\"B\"\n", "1\n\"\" \"B\"\n",
                "1\n\"A\" \"B\n", "1\n\"A\" \"B\" lixo\n"};
        for (int i = 0; i < invalidos.length; i++) {
            final String texto = invalidos[i];
            testar("entrada invalida " + (i + 1), () -> rejeita(IllegalArgumentException.class, () -> ler(texto)));
        }
        testar("arquivo inexistente", () -> {
            Path pasta = Files.createTempDirectory("alest-ausente-");
            try {
                rejeita(java.io.FileNotFoundException.class,
                        () -> new LeitorFamilias(pasta.resolve("ausente.txt").toString()).ler());
            } finally { Files.delete(pasta); }
        });
        testar("Arvore: folha e insercao por indice", () -> {
            Arvore raiz = new Arvore("Raiz");
            igual(1, raiz.tamanho()); igual(0, raiz.altura()); igual(null, raiz.getAscendente());
            Arvore a = new Arvore("A"); Arvore b = new Arvore("B");
            raiz.adicionarFilho(a); raiz.inserirFilho(0, b);
            igual(2, raiz.quantidadeFilhos()); igual(3, raiz.tamanho());
            verdade(raiz.getFilho(0) == b); verdade(a.getAscendente() == raiz);
        });
        testar("Arvore: remocao e indices invalidos", () -> {
            Arvore raiz = new Arvore("Raiz"); Arvore filho = new Arvore("Filho");
            raiz.adicionarFilho(filho);
            igual(null, raiz.getFilho(-1)); igual(null, raiz.removerFilho(1));
            raiz.inserirFilho(-1, new Arvore("Invalido"));
            igual(1, raiz.quantidadeFilhos());
            verdade(raiz.removerFilho(0) == filho);
            igual(null, filho.getAscendente()); igual(1, raiz.tamanho());
        });
        testar("Arvore: altura com ramo mais profundo antes do ultimo filho", () -> {
            Arvore raiz = new Arvore("Raiz"); Arvore profundo = new Arvore("Profundo");
            profundo.adicionarFilho(new Arvore("Neto"));
            raiz.adicionarFilho(profundo); raiz.adicionarFilho(new Arvore("Folha"));
            igual(2, raiz.altura());
        });
        testar("Arvore: ciclos e segundo pai rejeitados nas duas insercoes", () -> {
            Arvore raiz = new Arvore("Raiz"); Arvore filho = new Arvore("Filho");
            Arvore outra = new Arvore("Outra");
            rejeita(IllegalArgumentException.class, () -> raiz.adicionarFilho(raiz));
            rejeita(IllegalArgumentException.class, () -> raiz.inserirFilho(0, raiz));
            raiz.adicionarFilho(filho);
            rejeita(IllegalArgumentException.class, () -> filho.inserirFilho(0, raiz));
            rejeita(IllegalArgumentException.class, () -> outra.adicionarFilho(filho));
            rejeita(IllegalArgumentException.class, () -> outra.inserirFilho(0, filho));
            igual(2, raiz.tamanho()); igual(1, raiz.altura());
            igual(0, outra.quantidadeFilhos()); verdade(filho.getAscendente() == raiz);
        });
        testar("Arvore: subarvore removida pode receber novo pai", () -> {
            Arvore raiz = new Arvore("Raiz"); Arvore filho = new Arvore("Filho");
            filho.adicionarFilho(new Arvore("Neto")); raiz.adicionarFilho(filho);
            verdade(raiz.removerFilho(0) == filho);
            igual(1, raiz.tamanho()); igual(0, raiz.altura());
            verdade(filho.ehRaiz()); igual(2, filho.tamanho());
            Arvore novaRaiz = new Arvore("Nova raiz"); novaRaiz.inserirFilho(0, filho);
            igual(3, novaRaiz.tamanho()); igual(2, novaRaiz.altura());
            verdade(filho.getAscendente() == novaRaiz);
        });
        testar("Arvore: nomes invalidos e filho nulo rejeitados", () -> {
            rejeita(IllegalArgumentException.class, () -> new Arvore(null));
            rejeita(IllegalArgumentException.class, () -> new Arvore(""));
            rejeita(IllegalArgumentException.class, () -> new Arvore("   "));
            Arvore pessoa = new Arvore("Arvore");
            rejeita(IllegalArgumentException.class, () -> pessoa.adicionarFilho(null));
            igual(1, pessoa.tamanho());
        });
        testar("Floresta: nomes invalidos nao alteram os vinculos", () -> {
            FlorestaGenealogica f = exemplo();
            rejeita(IllegalArgumentException.class, () -> f.adicionarRelacao(null, "Filho"));
            rejeita(IllegalArgumentException.class, () -> f.adicionarRelacao("Pai A", "   "));
            rejeita(IllegalArgumentException.class, () -> ler("1\n\"   \" \"Filho\"\n"));
            igual(5, f.buscar("Avo").tamanho());
        });
        System.out.println("\nResultado: " + passou + " passaram; " + falhou + " falharam.");
        if (falhou > 0) System.exit(1);
    }

    private static FlorestaGenealogica exemplo() {
        FlorestaGenealogica f = new FlorestaGenealogica();
        f.adicionarRelacao("Avo", "Pai A"); f.adicionarRelacao("Avo", "Pai B");
        f.adicionarRelacao("Pai A", "Neto A"); f.adicionarRelacao("Pai B", "Neto B");
        return f;
    }
    private static int contar(Arvore p) {
        int total = 1;
        for (Arvore filho : p.getFilhos()) total += contar(filho);
        return total;
    }
    private static FlorestaGenealogica ler(String texto) throws Exception {
        Path arquivo = Files.createTempFile("alest-teste-", ".txt");
        try {
            Files.writeString(arquivo, texto, StandardCharsets.UTF_8);
            return new LeitorFamilias(arquivo.toString()).ler();
        } finally { Files.deleteIfExists(arquivo); }
    }
    private static void testar(String nome, Caso caso) {
        try { caso.executar(); passou++; System.out.println("OK: " + nome); }
        catch (Throwable erro) { falhou++; System.out.println("FALHOU: " + nome + " -> " + erro); }
    }
    private static void igual(Object esperado, Object recebido) {
        if (!java.util.Objects.equals(esperado, recebido))
            throw new AssertionError("esperado=" + esperado + ", recebido=" + recebido);
    }
    private static void verdade(boolean valor) {
        if (!valor) throw new AssertionError("condicao falsa");
    }
    private static void rejeita(Class<? extends Throwable> tipo, Caso caso) throws Exception {
        try { caso.executar(); }
        catch (Exception erro) { if (tipo.isInstance(erro)) return; throw erro; }
        throw new AssertionError("Esperava " + tipo.getSimpleName());
    }
}
