package Classes;

import java.sql.Connection;

public class Teste {
    public static void main(String[] args) {
        try {
            Connection teste = Conexao.conectar();

            if (teste != null) {
                System.out.println("Conexão OK!");
            } else {
                System.out.println("Falha na conexão");
            }

        } catch (Exception e) {
            System.out.println("Erro ao tentar conectar:");
            System.out.println(e.getMessage());
        }
    }
}
