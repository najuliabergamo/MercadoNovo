package Classes;

import java.awt.EventQueue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import net.miginfocom.swing.MigLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

public class Cupom extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    public Cupom(Usuario usuario, double total, List<ItemCompra> itensComprados) {

        // 🔥 Tratamento de exceção para argumentos inválidos
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo ao gerar o cupom!");
        }
        if (itensComprados == null || itensComprados.isEmpty()) {
            throw new IllegalArgumentException("A lista de itens não pode ser vazia!");
        }
        if (total <= 0) {
            throw new IllegalArgumentException("Valor total inválido para o cupom!");
        }

        setTitle("Cupom - Compra Finalizada");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(450, 400));
        
        contentPane = new JPanel();
        contentPane.setBackground(new Color(208, 251, 253));
        contentPane.setBorder(new EmptyBorder(30, 30, 30, 30));
        setContentPane(contentPane);
        
        // MIGLAYOUT: wrap 1 = 1 coluna, fill = preenche tudo
        contentPane.setLayout(new MigLayout(
            "wrap 1, fill, insets 30",
            "[grow]",  // coluna única que cresce
            "[]20[]10[]20[]10[]10[]"  // linhas com espaçamentos
        ));

        // ============= TÍTULO =============
        JLabel lblTitulo = new JLabel("Compra Finalizada com Sucesso!");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
        contentPane.add(lblTitulo, "align center");

        // ============= INFORMAÇÕES =============
        JPanel panelInfo = new JPanel(new MigLayout("wrap 1, insets 10", "[grow]", "[]5[]5[]"));
        panelInfo.setBackground(new Color(255, 255, 255));
        panelInfo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel lblCliente = new JLabel("Cliente: " + usuario.getNome());
        lblCliente.setFont(new Font("Tahoma", Font.PLAIN, 14));
        panelInfo.add(lblCliente, "growx");

        JLabel lblCpf = new JLabel("CPF: " + usuario.getCpf());
        lblCpf.setFont(new Font("Tahoma", Font.PLAIN, 14));
        panelInfo.add(lblCpf, "growx");

        JLabel lblTotal = new JLabel("Total: R$ " + String.format("%.2f", total));
        lblTotal.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTotal.setForeground(new Color(0, 100, 0));
        panelInfo.add(lblTotal, "growx, gaptop 5");

        contentPane.add(panelInfo, "growx");

        // ============= BOTÃO NOTA FISCAL =============
        JButton btnNotaFiscal = new JButton("Emitir Nota Fiscal");
        btnNotaFiscal.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnNotaFiscal.setBackground(new Color(128, 255, 128));
        contentPane.add(btnNotaFiscal, "growx, height 40px");

        // 🔥 Tratamento da ação de gerar nota
        btnNotaFiscal.addActionListener(e -> {
            try {
                StringBuilder nota = new StringBuilder();

                nota.append("═══════════════════════════════════════\n");
                nota.append("           NOTA FISCAL\n");
                nota.append("═══════════════════════════════════════\n\n");
                nota.append("Cliente: ").append(usuario.getNome()).append("\n");
                nota.append("CPF: ").append(usuario.getCpf()).append("\n\n");
                nota.append("───────────────────────────────────────\n");
                nota.append("ITENS COMPRADOS:\n");
                nota.append("───────────────────────────────────────\n\n");

                for (ItemCompra item : itensComprados) {

                    // Tratamento contra item nulo
                    if (item == null) {
                        throw new IllegalArgumentException("Item da compra está nulo!");
                    }

                    // Tratamento contra valores inválidos
                    if (item.getQuantidade() <= 0 || item.getPreco() <= 0) {
                        throw new IllegalArgumentException("Valores inválidos no item " + item.getNome());
                    }

                    nota.append(String.format("%-25s\n", item.getNome()));
                    nota.append(String.format("  Quantidade: %-5d Preço: R$ %8.2f\n", 
                        item.getQuantidade(), item.getPreco()));
                    nota.append(String.format("  Subtotal: R$ %8.2f\n\n", item.getSubtotal()));
                }

                nota.append("───────────────────────────────────────\n");
                nota.append(String.format("TOTAL: R$ %8.2f\n", total));
                nota.append("═══════════════════════════════════════\n");
                nota.append("\n        Obrigado pela compra!\n");

                // Exibe a nota
                JTextArea textArea = new JTextArea(nota.toString());
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                textArea.setEditable(false);
                textArea.setBackground(new Color(255, 255, 240));
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(450, 400));
                
                JOptionPane.showMessageDialog(
                    Cupom.this, 
                    scrollPane, 
                    "Nota Fiscal", 
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception ex) {
                // Exibe erro na geração da nota fiscal
                JOptionPane.showMessageDialog(
                    Cupom.this,
                    "Erro ao gerar nota fiscal: " + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        });

        // ============= BOTÃO VOLTAR =============
        JButton voltarCupom = new JButton("Fazer Nova Compra");
        voltarCupom.setBackground(new Color(255, 200, 150));
        voltarCupom.setFont(new Font("Tahoma", Font.PLAIN, 13));
        contentPane.add(voltarCupom, "growx, height 35px");

        voltarCupom.addActionListener(e -> {
            try {
                Compras telaCompras = new Compras(usuario);
                telaCompras.setVisible(true);
                this.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao voltar para compras: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // ============= BOTÃO SAIR =============
        JButton btnSair = new JButton("Sair do Sistema");
        btnSair.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnSair.setBackground(new Color(255, 149, 149));
        contentPane.add(btnSair, "growx, height 35px");

        btnSair.addActionListener(e -> {
            int resposta = JOptionPane.showConfirmDialog(
                this, 
                "Deseja realmente sair do sistema?", 
                "Confirmar Saída", 
                JOptionPane.YES_NO_OPTION
            );
            if (resposta == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Usuario teste = new Usuario("Ana Júlia", "12345678901");

                List<ItemCompra> itens = java.util.Arrays.asList(
                    new ItemCompra("Arroz", 2, 10.50),
                    new ItemCompra("Feijão", 1, 8.30),
                    new ItemCompra("Macarrão", 3, 5.50)
                );

                Cupom frame = new Cupom(teste, 45.10, itens);
                frame.setVisible(true);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Erro ao iniciar Cupom: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}