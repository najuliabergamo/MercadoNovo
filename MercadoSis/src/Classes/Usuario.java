package Classes;

public class Usuario {

    private String nome;
    private String cpf;

    public Usuario(String nome, String cpf) {

        // ----- TRATAMENTO DE EXCEÇÕES -----

        // Nome nulo ou vazio
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode estar vazio.");
        }

        // CPF nulo ou vazio
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("O CPF não pode estar vazio.");
        }

        // CPF precisa ter exatamente 11 números
        if (!cpf.matches("\\d{11}")) {
            throw new IllegalArgumentException("CPF inválido! Deve conter exatamente 11 dígitos.");
        }

        // ----- ATRIBUIÇÃO -----
        this.nome = nome;
        this.cpf = cpf;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }
}
