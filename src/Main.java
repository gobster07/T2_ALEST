import java.io.FileNotFoundException;

public class Main {
    public static void main(String[] args) {
        LeitorFamilias leitor = new LeitorFamilias("familias.txt");

        try {
            FlorestaGenealogica floresta = leitor.ler();

            System.out.println("Rickard Stark e ancestral de Arya Stark? " + floresta.ehAncestral("Rickard Stark", "Arya Stark"));

            System.out.println("Sansa Stark e Arya Stark sao irmaos? " + floresta.saoIrmaos("Sansa Stark", "Arya Stark"));

            System.out.println("Robb Stark e Jon Snow sao irmaos? " + floresta.saoIrmaos("Robb Stark", "Jon Snow"));

            System.out.println("Robb Stark e Jon Snow sao primos? " + floresta.saoPrimos("Robb Stark", "Jon Snow"));

            System.out.println("Ancestral comum mais proximo de Robb Stark e Jon Snow: " + floresta.ancestralComumMaisProximo("Robb Stark", "Jon Snow"));
        } catch (FileNotFoundException | IllegalArgumentException e) {
            System.err.println("Erro ao carregar familias.txt: " + e.getMessage());
        }
    }
}
