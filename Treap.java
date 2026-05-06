import java.util.Random;

public class Treap implements OrderedTree {
    
    private static final Random rng = new Random();

    private class Node {
        int N;
        int preco;
        String nome;
        Node left, right;
        int prioridade;

        Node(int preco, String nome) {
            this.preco = preco;
            this.nome = nome;
            this.prioridade = rng.nextInt();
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
    
    private int size(Node x) {
        return (x == null) ? 0 : x.N;
    }

    private Node[] divide(Node x, int limite) {
        if (x == null) return new Node[] {null, null};

        if (x.preco <= limite) {
            Node[] p = divide(x.right, limite);
            x.right = p[0];
            x.N = 1 + size(x.left) + size(x.right);
            return new Node[] {x, p[1]};
        } else {
            Node[] p = divide(x.left, limite);
            x.left = p[1];
            x.N = 1 + size(x.left) + size(x.right);
            return new Node[] {p[0], x};
        }
    }

    private Node junta(Node a, Node b) {
        if (a == null) return b;
        if (b == null) return a;

        if (a.prioridade > b.prioridade) {
            a.right = junta(a.right, b);
            a.N = 1 + size(a.left) + size(a.right);
            return a;
        } else {
            b.left = junta(a, b.left);
            b.N = 1 + size(b.left) + size(b.right);
            return b;
        }
    }

    private Node kesimoMaior(Node x, int k) {
        while (x != null) {
            int tamanhoDireita = size(x.right);

            if (k < tamanhoDireita) {
                x = x.right;
            } else if (k == tamanhoDireita) {
                return x;
            } else {
                k = k - tamanhoDireita - 1;
                x = x.left;
            }
        }

        return null;
    }

    private Node rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        y.right = x;
        x.N = 1 + size(x.left) + size(x.right);
        y.N = 1 + size(y.left) + size(y.right);
        return y;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        x.N = 1 + size(x.left) + size(x.right);
        y.N = 1 + size(y.left) + size(y.right);
        return y;
    }

    private Node insere(Node x, int preco, String nome) {
        if (x == null) return new Node(preco, nome);

        if (preco < x.preco) {
            x.left = insere(x.left, preco, nome);
            if (x.left.prioridade > x.prioridade) {
                x = rotateRight(x);
            }
        } else if (preco > x.preco) {
            x.right = insere(x.right, preco, nome);
            if (x.right.prioridade > x.prioridade) {
                x = rotateLeft(x);
            }
        } else {
            x.nome = nome;
        }

        x.N = 1 + size(x.left) + size(x.right);
        return x;
    }

    @Override
    public void insere(int preco, String nome) {
        root = insere(root, preco, nome);
    }

    @Override
    public String busca(int preco) {
        Node x = root;
        while (x != null) {
            if (preco < x.preco) x = x.left;
            else if (preco > x.preco) x = x.right;
            else return x.nome;
        }

        return null;
    }

    @Override
    public int conta(int limite) {
        return conta(root, limite);
    }

    private int conta(Node x, int limite) {
        if (x == null) return 0;

        if (x.preco <= limite) {
            return 1 + size(x.left) + conta(x.right, limite);
        } else {
            return conta(x.left, limite);
        }
    }

    @Override
    public String nesimo(int n, int limite) {
        Node[] partes = divide(root, limite);
        Node L = partes[0];
        Node R = partes[1];

        Node resp = kesimoMaior(L, n);

        root = junta(L, R);

        return (resp == null) ? null : resp.nome;
    }

    @Override
    public int verifica() {
        ensure(éBST(root, null, null), "BST invalida na treap");
        ensure(éHeap(root), "Heap invalido na treap");
        ensure(éTamanhoConsistente(root), "Tamanhos inconsistentes na treap");
        return somaProfundidades(root, 0);
    }

    private boolean éBST(Node x, Integer min, Integer max) {
        if (x == null) return true;
        if (min != null && x.preco <= min) return false;
        if (max != null && x.preco >= max) return false;
        return éBST(x.left, min, x.preco) && éBST(x.right, x.preco, max);
    }

    private boolean éHeap(Node x) {
        if (x == null) return true;
        if (x.left != null && x.left.prioridade > x.prioridade) return false;
        if (x.right != null && x.right.prioridade > x.prioridade) return false;
        return éHeap(x.left) && éHeap(x.right);
    }

    private boolean éTamanhoConsistente(Node x) {
        if (x == null) return true;
        if (x.N != 1 + size(x.left) + size(x.right)) return false;
        return éTamanhoConsistente(x.left) && éTamanhoConsistente(x.right);
    }

    private int somaProfundidades(Node x, int profundidade) {
        if (x == null) return 0;
        return profundidade
            + somaProfundidades(x.left, profundidade + 1)
            + somaProfundidades(x.right, profundidade + 1);
    }
}
