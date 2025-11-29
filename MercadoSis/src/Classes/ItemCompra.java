package Classes;

public class ItemCompra {
    private String nome;
    private int quantidade;
    private double preco;

    public ItemCompra(String nome, int quantidade, double preco) {

        //  Tratamento contra nome nulo ou vazio
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto não pode ser vazio!");
        }

        // Quantidade negativa ou zero (isso geraria erro no Cupom e Compras)
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero!");
        }

        // Preço inválido
        if (preco <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero!");
        }

        this.nome = nome;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    public String getNome() { 
        return nome; 
    }

    public int getQuantidade() { 
        return quantidade; 
    }

    public double getPreco() { 
        return preco; 
    }

    public double getSubtotal() { 
        return preco * quantidade; 
    }
}
