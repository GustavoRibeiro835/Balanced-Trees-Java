public class Splay implements OrderedTree {

    private static final class Node {
        final int preco;
        String nome;
        Node left;
        Node right;
        Node parent;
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

    private void recomputeUpwards(Node node) {
        while (node != null) {
            atualiza(node);
            node = node.parent;
        }
    }

    private void rotateLeft(Node node) {
        Node child = node.right;
        Node parent = node.parent;

        node.right = child.left;
        if (child.left != null) {
            child.left.parent = node;
        }

        child.left = node;
        node.parent = child;
        child.parent = parent;

        if (parent == null) {
            root = child;
        } else if (parent.left == node) {
            parent.left = child;
        } else {
            parent.right = child;
        }

        atualiza(node);
        atualiza(child);
    }

    private void rotateRight(Node node) {
        Node child = node.left;
        Node parent = node.parent;

        node.left = child.right;
        if (child.right != null) {
            child.right.parent = node;
        }

        child.right = node;
        node.parent = child;
        child.parent = parent;

        if (parent == null) {
            root = child;
        } else if (parent.left == node) {
            parent.left = child;
        } else {
            parent.right = child;
        }

        atualiza(node);
        atualiza(child);
    }

    private void splay(Node node) {
        while (node != null && node.parent != null) {
            Node parent = node.parent;
            Node grandparent = parent.parent;

            if (grandparent == null) {
                if (parent.left == node) {
                    rotateRight(parent);
                } else {
                    rotateLeft(parent);
                }
            } else if (grandparent.left == parent && parent.left == node) {
                rotateRight(grandparent);
                rotateRight(parent);
            } else if (grandparent.right == parent && parent.right == node) {
                rotateLeft(grandparent);
                rotateLeft(parent);
            } else if (grandparent.left == parent) {
                rotateLeft(parent);
                rotateRight(grandparent);
            } else {
                rotateRight(parent);
                rotateLeft(grandparent);
            }
        }
    }

    @Override
    public void insere(int preco, String nome) {
        if (root == null) {
            root = new Node(preco, nome);
            return;
        }

        Node node = root;
        Node parent = null;

        while (node != null) {
            parent = node;
            if (preco < node.preco) {
                node = node.left;
            } else if (preco > node.preco) {
                node = node.right;
            } else {
                node.nome = nome;
                splay(node);
                return;
            }
        }

        Node novo = new Node(preco, nome);
        novo.parent = parent;
        if (preco < parent.preco) {
            parent.left = novo;
        } else {
            parent.right = novo;
        }
        recomputeUpwards(parent);
        splay(novo);
    }

    @Override
    public String busca(int preco) {
        Node node = root;
        Node last = null;

        while (node != null) {
            last = node;
            if (preco < node.preco) {
                node = node.left;
            } else if (preco > node.preco) {
                node = node.right;
            } else {
                splay(node);
                return root.nome;
            }
        }

        if (last != null) {
            splay(last);
        }
        return null;
    }

    private Node floorNode(int limite) {
        Node node = root;
        Node best = null;
        Node last = null;

        while (node != null) {
            last = node;
            if (node.preco <= limite) {
                best = node;
                node = node.right;
            } else {
                node = node.left;
            }
        }

        if (best != null) {
            splay(best);
            return root;
        }

        if (last != null) {
            splay(last);
        }
        return null;
    }

    @Override
    public int conta(int limite) {
        if (root == null) {
            return 0;
        }

        Node best = floorNode(limite);
        if (best == null) {
            return 0;
        }
        return size(root.left) + 1;
    }

    private Node kesimoMaior(Node node, int k) {
        while (node != null) {
            int rightSize = size(node.right);
            if (k < rightSize) {
                node = node.right;
            } else if (k == rightSize) {
                return node;
            } else {
                k -= rightSize + 1;
                node = node.left;
            }
        }
        return null;
    }

    @Override
    public String nesimo(int n, int limite) {
        if (root == null) {
            return null;
        }

        Node best = floorNode(limite);
        if (best == null) {
            return null;
        }
        if (n == 0) {
            return root.nome;
        }

        Node node = kesimoMaior(root.left, n - 1);
        if (node == null) {
            return null;
        }

        splay(node);
        return root.nome;
    }

    @Override
    public int verifica() {
        ensure(root == null || root.parent == null, "Raiz da splay com pai invalido");
        ensure(éBST(root, null, null), "BST invalida na splay");
        ensure(éParentConsistente(root, null), "Ponteiros de pai invalidos na splay");
        ensure(éTamanhoConsistente(root), "Tamanhos inconsistentes na splay");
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

    private boolean éParentConsistente(Node node, Node expectedParent) {
        if (node == null) {
            return true;
        }
        if (node.parent != expectedParent) {
            return false;
        }
        return éParentConsistente(node.left, node) && éParentConsistente(node.right, node);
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
