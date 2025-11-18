package Classes;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.util.List;

public class Cupom extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

  
    public Cupom(Usuario usuario, double total, List<ItemCompra> itensComprados) {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 450, 350);
        contentPane = new JPanel();
        contentPane.setBackground(new Color(208, 251, 253));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblNewLabel = new JLabel("Compra finalizada com sucesso!");
        lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblNewLabel.setBounds(80, 40, 300, 20);
        contentPane.add(lblNewLabel);

        JButton btnNotaFiscal = new JButton("Emitir Nota Fiscal");
        btnNotaFiscal.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnNotaFiscal.setBackground(new Color(128, 255, 128));
        btnNotaFiscal.setBounds(80, 100, 260, 25);
        contentPane.add(btnNotaFiscal);

        btnNotaFiscal.addActionListener(e -> {
            StringBuilder nota = new StringBuilder();

            nota.append("    NOTA FISCAL\n\n");
            nota.append("Cliente: ").append(usuario.getNome()).append("\n");
            nota.append("CPF: ").append(usuario.getCpf()).append("\n\n");
            nota.append("Itens comprados:\n");

            for (ItemCompra item : itensComprados) {
                nota.append(item.getNome())
                    .append(" - Quantidade: ").append(item.getQuantidade())
                    .append(" - Preço un.: R$ ").append(String.format("%.2f", item.getPreco()))
                    .append(" - Subtotal: R$ ").append(String.format("%.2f", item.getSubtotal()))
                    .append("\n");
            }

            nota.append("\nTOTAL: R$ ").append(String.format("%.2f", total));

            JOptionPane.showMessageDialog(Cupom.this, nota.toString());
        });

        JButton btnSair = new JButton("Sair");
        btnSair.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnSair.setBackground(new Color(128, 255, 128));
        btnSair.setBounds(80, 140, 260, 25);
        contentPane.add(btnSair);

        JButton voltarCupom = new JButton("Voltar");
        voltarCupom.setBackground(new Color(255, 149, 149));
        voltarCupom.setFont(new Font("Tahoma", Font.PLAIN, 13));
        voltarCupom.setBounds(80, 180, 260, 25);
        contentPane.add(voltarCupom);

        voltarCupom.addActionListener(e -> {
            Compras telaCompras = new Compras(usuario);
            telaCompras.setVisible(true);
            this.dispose();
        });

        btnSair.addActionListener(e -> System.exit(0));
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Usuario teste = new Usuario("Ana Júlia", "12345678901");

                List<ItemCompra> itens = java.util.Arrays.asList(
                        new ItemCompra("Arroz", 2, 10.50),
                        new ItemCompra("Feijão", 1, 8.30)
                );

                Cupom frame = new Cupom(teste, 29.30, itens);
                frame.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
