package Classes;

import javax.swing.JOptionPane;

public class Main {

    public static void main(String[] args) {
        try {
            Cadastro frame = new Cadastro();
            frame.setVisible(true);
        } catch (Exception e) {
            // Mensagem para o usuário
            JOptionPane.showMessageDialog(
                null, 
                "Erro ao iniciar o sistema: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE
            );

            // Mostra no console
            e.printStackTrace();

            // Lança exceção para evitar que o programa continue quebrado
            throw new RuntimeException("Falha crítica ao iniciar o sistema.", e);
        }
    }
}
