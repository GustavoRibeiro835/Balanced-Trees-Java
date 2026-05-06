public interface OrderedTree {
    void insere(int preco, String nome);

    String busca(int preco);

    int conta(int limite);

    String nesimo(int n, int limite);

    int verifica();
}
