package Classes;

public class ItemCompra {
    private String nome;
    private int quantidade;
    private double preco;

    public ItemCompra(String nome, int quantidade, double preco) {
        this.nome = nome;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    public String getNome() { return nome; }
    public int getQuantidade() { return quantidade; }
    public double getPreco() { return preco; }
    public double getSubtotal() { return preco * quantidade; }
}
