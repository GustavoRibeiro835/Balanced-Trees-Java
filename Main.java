import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    private static OrderedTree createTree(int tipo) {
        switch (tipo) {
            case 1:
                return new BST();
            case 2:
                return new RBTree();
            case 3:
                return new Treap();
            case 4:
                return new Splay();
            default:
                throw new IllegalArgumentException("Tipo de arvore invalido: " + tipo);
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        String firstLine = reader.readLine();
        if (firstLine == null) {
            return;
        }

        OrderedTree tree = createTree(Integer.parseInt(firstLine.trim()));

        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+", 3);
            char command = parts[0].charAt(0);

            switch (command) {
                case 'I' -> {
                    int preco = Integer.parseInt(parts[1]);
                    String nome = parts[2];
                    tree.insere(preco, nome);
                }
                case 'B' -> {
                    int preco = Integer.parseInt(parts[1]);
                    System.out.println(tree.busca(preco));
                }
                case 'C' -> {
                    int limite = Integer.parseInt(parts[1]);
                    System.out.println(tree.conta(limite));
                }
                case 'N' -> {
                    int n = Integer.parseInt(parts[1]);
                    int limite = Integer.parseInt(parts[2]);
                    System.out.println(tree.nesimo(n, limite));
                }
                case 'V' -> System.out.println(tree.verifica());
                default -> throw new IllegalArgumentException("Comando invalido: " + command);
            }
        }
    }
}
