package Classes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String URL = "jdbc:mysql://localhost:3306/mercado"; 
    private static final String USER = "root"; 
    private static final String PASSWORD = ""; 

    public static Connection conectar() {

        try {
            // TRATAMENTO DE EXCEÇÃO — DRIVER NÃO ENCONTRADO
            Class.forName("com.mysql.cj.jdbc.Driver");

            // TRATAMENTO DE EXCEÇÃO — TENTATIVA DE CONEXÃO
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conectado ao MySQL!");

            return conn;

        } catch (ClassNotFoundException e) {
            // ERRO GRAVE: DRIVER DO MYSQL NÃO ENCONTRADO
            System.out.println("Driver JDBC não encontrado: " + e.getMessage());

            // Podemos lançar a exceção para o Login tratar:
            // throw new RuntimeException("Driver não encontrado!", e);

        } catch (SQLException e) {
            // ERRO DE BANCO DE DADOS (SENHA ERRADA, BANCO OFFLINE, URL ERRADA...)
            System.out.println("Erro ao conectar ao MySQL: " + e.getMessage());

            // Podemos relançar a exceção:
            // throw new RuntimeException("Falha na conexão com o banco!", e);

        } catch (Exception e) {
            // PEGA QUALQUER OUTRO ERRO IMPREVISTO
            System.out.println("Erro inesperado: " + e.getMessage());

            // throw new RuntimeException("Erro inesperado ao conectar!", e);
        }

        // SE DER ERRO, RETORNA NULL — compatível com seu Login atual
        return null;
    }
}
