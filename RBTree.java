public class RBTree implements OrderedTree {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static final class Node {
        final int preco;
        String nome;
        Node left;
        Node right;
        int N;
        boolean cor;

        Node(int preco, String nome, boolean cor) {
            this.preco = preco;
            this.nome = nome;
            this.cor = cor;
            this.N = 1;
        }
    }

    private Node root;

    private static void ensure(boolean condition, String message) {
        assert condition : message;
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private boolean éVermelho(Node node) {
        return node != null && node.cor == RED;
    }

    private int size(Node node) {
        return node == null ? 0 : node.N;
    }

    private void update(Node node) {
        if (node != null) {
            node.N = 1 + size(node.left) + size(node.right);
        }
    }

    private Node rotateRight(Node node) {
        Node child = node.left;
        node.left = child.right;
        child.right = node;
        child.cor = node.cor;
        node.cor = RED;
        child.N = node.N;
        update(node);
        return child;
    }

    private Node rotateLeft(Node node) {
        Node child = node.right;
        node.right = child.left;
        child.left = node;
        child.cor = node.cor;
        node.cor = RED;
        child.N = node.N;
        update(node);
        return child;
    }

    private void flipcolors(Node node) {
        node.cor = !node.cor;
        node.left.cor = !node.left.cor;
        node.right.cor = !node.right.cor;
    }

    @Override
    public void insere(int preco, String nome) {
        root = insere(root, preco, nome);
        root.cor = BLACK;
    }

    private Node insere(Node node, int preco, String nome) {
        if (node == null) {
            return new Node(preco, nome, RED);
        }

        if (preco < node.preco) {
            node.left = insere(node.left, preco, nome);
        } else if (preco > node.preco) {
            node.right = insere(node.right, preco, nome);
        } else {
            node.nome = nome;
        }

        if (éVermelho(node.right) && !éVermelho(node.left)) {
            node = rotateLeft(node);
        }
        if (éVermelho(node.left) && éVermelho(node.left.left)) {
            node = rotateRight(node);
        }
        if (éVermelho(node.left) && éVermelho(node.right)) {
            flipcolors(node);
        }

        update(node);
        return node;
    }

    @Override
    public String busca(int preco) {
        Node node = root;
        while (node != null) {
            if (preco < node.preco) {
                node = node.left;
            } else if (preco > node.preco) {
                node = node.right;
            } else {
                return node.nome;
            }
        }
        return null;
    }

    @Override
    public int conta(int limite) {
        return conta(root, limite);
    }

    private int conta(Node node, int limite) {
        if (node == null) {
            return 0;
        }
        if (limite < node.preco) {
            return conta(node.left, limite);
        }
        return size(node.left) + 1 + conta(node.right, limite);
    }

    @Override
    public String nesimo(int n, int limite) {
        int total = conta(limite);
        int k = total - n - 1;
        Node node = select(root, k);
        return node == null ? null : node.nome;
    }

    private Node select(Node node, int k) {
        while (node != null) {
            int leftSize = size(node.left);
            if (k < leftSize) {
                node = node.left;
            } else if (k == leftSize) {
                return node;
            } else {
                k -= leftSize + 1;
                node = node.right;
            }
        }
        return null;
    }

    @Override
    public int verifica() {
        ensure(!éVermelho(root), "Raiz da rubro-negra precisa ser preta");
        ensure(éBST(root, null, null), "BST invalida na rubro-negra");
        ensure(éTamanhoConsistente(root), "Tamanhos inconsistentes na rubro-negra");
        ensure(é23(root), "Violacao das restricoes rubro-negras");
        ensure(blackHeight(root) >= 0, "Altura negra inconsistente");
        return somaProfundidades(root, 0);
    }

    private boolean éBST(Node node, Integer min, Integer max) {
        if (node == null) {
            return true;
        }
        if (min != null && node.preco <= min) {
            return false;
        }
        if (max != null && node.preco >= max) {
            return false;
        }
        return éBST(node.left, min, node.preco) && éBST(node.right, node.preco, max);
    }

    private boolean éTamanhoConsistente(Node node) {
        if (node == null) {
            return true;
        }
        if (node.N != 1 + size(node.left) + size(node.right)) {
            return false;
        }
        return éTamanhoConsistente(node.left) && éTamanhoConsistente(node.right);
    }

    private boolean é23(Node node) {
        if (node == null) {
            return true;
        }
        if (éVermelho(node.right)) {
            return false;
        }
        if (éVermelho(node) && éVermelho(node.left)) {
            return false;
        }
        return é23(node.left) && é23(node.right);
    }

    private int blackHeight(Node node) {
        if (node == null) {
            return 0;
        }
        int left = blackHeight(node.left);
        int right = blackHeight(node.right);
        if (left < 0 || right < 0 || left != right) {
            return -1;
        }
        return left + (node.cor == BLACK ? 1 : 0);
    }

    private int somaProfundidades(Node node, int depth) {
        if (node == null) {
            return 0;
        }
        return depth + somaProfundidades(node.left, depth + 1) + somaProfundidades(node.right, depth + 1);
    }
}
