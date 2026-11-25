import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class TestesProjeto {
    private static int passou;
    private static int falhou;
    interface Caso { void executar() throws Exception; }

    public static void main(String[] args) throws Exception {
        testar("arquivo real: 8 familias e 86 pessoas", () -> {
            FlorestaGenealogica f = new LeitorFamilias("familias.txt").ler();
            igual(8, f.getRaizes().size());
            int total = 0;
            for (Pessoa raiz : f.getRaizes()) total += contar(raiz);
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
            Pessoa pai = f.buscar("Pai");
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
        testar("Tree: folha e insercao por indice", () -> {
            Tree raiz = new Tree("Raiz");
            igual(1, raiz.size()); igual(0, raiz.height()); igual(null, raiz.getParent());
            Tree a = new Tree("A"); Tree b = new Tree("B");
            raiz.addChild(a); raiz.addChild(0, b);
            igual(2, raiz.childrenCount()); igual(3, raiz.size());
            verdade(raiz.getChild(0) == b); verdade(a.getParent() == raiz);
        });
        testar("Tree: remocao e indices invalidos", () -> {
            Tree raiz = new Tree("Raiz"); Tree filho = new Tree("Filho");
            raiz.addChild(filho);
            igual(null, raiz.getChild(-1)); igual(null, raiz.removeChild(1));
            raiz.addChild(-1, new Tree("Invalido"));
            igual(1, raiz.childrenCount());
            verdade(raiz.removeChild(0) == filho);
            igual(null, filho.getParent()); igual(1, raiz.size());
        });
        testar("Tree: altura com ramo mais profundo antes do ultimo filho", () -> {
            Tree raiz = new Tree("Raiz"); Tree profundo = new Tree("Profundo");
            profundo.addChild(new Tree("Neto"));
            raiz.addChild(profundo); raiz.addChild(new Tree("Folha"));
            igual(2, raiz.height());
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
    private static int contar(Pessoa p) {
        int total = 1;
        for (Pessoa filho : p.getFilhos()) total += contar(filho);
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
