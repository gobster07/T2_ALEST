import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class LeitorFamilias {
    private final String nomeArquivo;

    public LeitorFamilias(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public FlorestaGenealogica ler() throws FileNotFoundException {
        FlorestaGenealogica floresta = new FlorestaGenealogica();
        try (Scanner entrada = new Scanner(new File(nomeArquivo), "UTF-8")) {
            if (!entrada.hasNextLine()) {
                throw new IllegalArgumentException("Falta a quantidade de relacoes na primeira linha.");
            }
            int quantidade = Integer.parseInt(entrada.nextLine().trim());
            if (quantidade < 0) {
                throw new IllegalArgumentException("Quantidade de relacoes invalida.");
            }

            for (int i = 0; i < quantidade; i++) {
                if (!entrada.hasNextLine()) {
                    throw new IllegalArgumentException("Faltam relacoes no arquivo.");
                }
                adicionarLinha(entrada.nextLine(), floresta, i + 2);
            }

            while (entrada.hasNextLine()) {
                if (!entrada.nextLine().isBlank()) {
                    throw new IllegalArgumentException("Ha mais relacoes que a quantidade informada.");
                }
            }
            if (entrada.ioException() != null) {
                throw new IllegalStateException("Falha ao ler o arquivo.", entrada.ioException());
            }
        }
        return floresta;
    }

    private void adicionarLinha(String linha, FlorestaGenealogica floresta, int numeroLinha) {
        String nomePai = "";
        String nomeFilho = "";
        int quantidadeAspas = 0;
        boolean temEspacoEntreNomes = false;

        for (int i = 0; i < linha.length(); i++) {
            char caractere = linha.charAt(i);

            if (caractere == '"') {
                quantidadeAspas++;
            } else if (quantidadeAspas == 1) {
                // Entre a primeira e a segunda aspa esta o nome do pai.
                nomePai = nomePai + caractere;
            } else if (quantidadeAspas == 3) {
                // Entre a terceira e a quarta aspa esta o nome do filho.
                nomeFilho = nomeFilho + caractere;
            } else if (!Character.isWhitespace(caractere)) {
                throw new IllegalArgumentException("Relacao invalida na linha " + numeroLinha);
            } else if (quantidadeAspas == 2) {
                temEspacoEntreNomes = true;
            }
        }

        if (quantidadeAspas != 4 || nomePai.isEmpty() || nomeFilho.isEmpty()
                || !temEspacoEntreNomes) {
            throw new IllegalArgumentException("Relacao invalida na linha " + numeroLinha);
        }

        floresta.adicionarRelacao(nomePai, nomeFilho);
    }
}
