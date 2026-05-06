public class BST implements OrderedTree {

    private static final class Node {
        final int preco;
        String nome;
        Node left;
        Node right;
        int N;

        Node(int preco, String nome) {
            this.preco = preco;
            this.nome = nome;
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

    private int size(Node node) {
        return node == null ? 0 : node.N;
    }

    private void atualiza(Node node) {
        if (node != null) {
            node.N = 1 + size(node.left) + size(node.right);
        }
    }

    @Override
    public void insere(int preco, String nome) {
        root = insere(root, preco, nome);
    }

    private Node insere(Node node, int preco, String nome) {
        if (node == null) {
            return new Node(preco, nome);
        }

        if (preco < node.preco) {
            node.left = insere(node.left, preco, nome);
        } else if (preco > node.preco) {
            node.right = insere(node.right, preco, nome);
        } else {
            node.nome = nome;
        }

        atualiza(node);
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
        Node node = nesimo(root, n, limite);
        return node == null ? null : node.nome;
    }

    private Node nesimo(Node node, int n, int limite) {
        if (node == null) {
            return null;
        }

        if (node.preco > limite) {
            return nesimo(node.left, n, limite);
        }

        int validosDireita = conta(node.right, limite);

        if (n < validosDireita) {
            return nesimo(node.right, n, limite);
        }

        if (n == validosDireita) {
            return node;
        }

        return nesimo(node.left, n - validosDireita - 1, limite);
        
    }

    @Override
    public int verifica() {
        ensure(éBST(root, null, null), "BST invalida");
        ensure(éTamanhoConsistente(root), "Tamanhos inconsistentes na BST");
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

    private int somaProfundidades(Node node, int depth) {
        if (node == null) {
            return 0;
        }
        return depth + somaProfundidades(node.left, depth + 1) + somaProfundidades(node.right, depth + 1);
    }
}
