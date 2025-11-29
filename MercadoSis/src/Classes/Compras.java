package Classes;

import java.awt.EventQueue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import net.miginfocom.swing.MigLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Vector;
import java.util.List;
import java.util.ArrayList;

public class Compras extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTable table;
    private Usuario usuario;
    private JTextArea carrinhoArea;

    public Compras(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException("O usuário não pode ser nulo!");
        }

        this.usuario = usuario;

        setTitle("Compras - " + usuario.getNome());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(650, 550));
        
        contentPane = new JPanel();
        contentPane.setBackground(new Color(208, 251, 253));
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(contentPane);
        
        contentPane.setLayout(new MigLayout(
            "wrap 1, fill, insets 15",
            "[grow]",  
            "[]15[grow 70]15[]15[grow 30]15[]"  
        ));

        JLabel lblTitulo = new JLabel("Boas Compras, " + usuario.getNome() + "!");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
        contentPane.add(lblTitulo, "align center");

        table = new JTable();
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setRowHeight(25);
        
        table.setModel(new DefaultTableModel(
            new Object[][] {},
            new String[] {"Selecionar", "ID", "Produto", "Valor", "Resumo", "Estoque", "Quantidade"}
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                if (columnIndex == 3) return Double.class;
                if (columnIndex == 5 || columnIndex == 6) return Integer.class;
                return Object.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 6;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY), 
            "Produtos Disponíveis"
        ));
        contentPane.add(scrollPane, "grow, height 70%");

        JLabel lblCarrinho = new JLabel("Seu Carrinho");
        lblCarrinho.setFont(new Font("Tahoma", Font.BOLD, 16));
        contentPane.add(lblCarrinho, "align center");

        carrinhoArea = new JTextArea();
        carrinhoArea.setEditable(false);
        carrinhoArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        carrinhoArea.setBackground(new Color(255, 255, 240));
        
        JScrollPane carrinhoScroll = new JScrollPane(carrinhoArea);
        carrinhoScroll.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        contentPane.add(carrinhoScroll, "grow, height 30%");

        JPanel panelBotoes = new JPanel(new MigLayout(
            "insets 0, fill", 
            "[grow][grow][grow]",  // 3 botões com tamanho igual
            ""
        ));
        panelBotoes.setBackground(new Color(208, 251, 253));

        JButton btnComprar = new JButton("Comprar");
        btnComprar.setBackground(new Color(128, 255, 128));
        btnComprar.setFont(new Font("Tahoma", Font.BOLD, 14));
        panelBotoes.add(btnComprar, "growx, height 40px");

        JButton btnVoltar = new JButton("Voltar");
        btnVoltar.setBackground(new Color(255, 200, 150));
        btnVoltar.setFont(new Font("Tahoma", Font.PLAIN, 14));
        panelBotoes.add(btnVoltar, "growx, height 40px");

        JButton btnSair = new JButton("Sair");
        btnSair.setBackground(new Color(255, 150, 150));
        btnSair.setFont(new Font("Tahoma", Font.PLAIN, 14));
        panelBotoes.add(btnSair, "growx, height 40px");

        contentPane.add(panelBotoes, "growx");

        btnVoltar.addActionListener(e -> {
            Login l = new Login();
            l.setVisible(true);
            this.dispose();
        });

        btnSair.addActionListener(e -> System.exit(0));

        btnComprar.addActionListener(e -> realizarCompra());

        table.getModel().addTableModelListener(e -> atualizarCarrinho());

        atualizarTabela();

        pack();
        setLocationRelativeTo(null);
    }

    private void atualizarCarrinho() {
        try {
            StringBuilder sb = new StringBuilder();
            double total = 0.0;

            for (int i = 0; i < table.getRowCount(); i++) {
                Boolean selecionado = (Boolean) table.getValueAt(i, 0);
                if (selecionado != null && selecionado) {
                    String nome = (String) table.getValueAt(i, 2);
                    double preco = (double) table.getValueAt(i, 3);

                    Object qtdObj = table.getValueAt(i, 6);

                    int qtd = 0;
                    try {
                        qtd = (qtdObj != null) ? (int) qtdObj : 0;
                    } catch (Exception erroQtd) {
                        JOptionPane.showMessageDialog(this, "Quantidade precisa ser um número inteiro!");
                        return;
                    }

                    double subtotal = preco * qtd;
                    sb.append(String.format("%-20s x%-3d = R$ %8.2f\n", nome, qtd, subtotal));
                    total += subtotal;
                }
            }

            if (total > 0) {
                sb.append("\n").append("=".repeat(45)).append("\n");
                sb.append(String.format("%-30s R$ %8.2f", "TOTAL:", total));
            } else {
                sb.append("Carrinho vazio.\nSelecione produtos e informe a quantidade.");
            }

            carrinhoArea.setText(sb.toString());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar carrinho: " + e.getMessage());
        }
    }

    private void realizarCompra() {

        List<ItemCompra> itensComprados = new ArrayList<>();
        double totalCompra = 0.0;
        boolean algumSelecionado = false;

        try {

            for (int i = 0; i < table.getRowCount(); i++) {
                Boolean selecionado = (Boolean) table.getValueAt(i, 0);
                if (selecionado == null || !selecionado) continue;

                algumSelecionado = true;

                String nome = (String) table.getValueAt(i, 2);
                double preco = (double) table.getValueAt(i, 3);
                int estoque = (int) table.getValueAt(i, 5);
                Object qtdObj = table.getValueAt(i, 6);

                if (qtdObj == null) {
                    JOptionPane.showMessageDialog(this, "Informe a quantidade desejada para: " + nome);
                    return;
                }

                int qtdDesejada;

                try {
                    qtdDesejada = (int) qtdObj;
                } catch (Exception erroQtd) {
                    JOptionPane.showMessageDialog(this, "A quantidade deve ser um número inteiro válido!");
                    return;
                }

                if (qtdDesejada <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantidade inválida para: " + nome);
                    return;
                }

                if (qtdDesejada > estoque) {
                    JOptionPane.showMessageDialog(this, 
                        "Quantidade maior que o estoque!\n" + nome + ": estoque = " + estoque);
                    return;
                }

                itensComprados.add(new ItemCompra(nome, qtdDesejada, preco));
                totalCompra += preco * qtdDesejada;
            }

            if (!algumSelecionado) {
                JOptionPane.showMessageDialog(this, "Selecione pelo menos um produto!");
                return;
            }

            int resp = JOptionPane.showConfirmDialog(
                this,
                "Confirmar compra?\nTotal: R$ " + String.format("%.2f", totalCompra),
                "Finalizar Compra",
                JOptionPane.YES_NO_OPTION
            );

            if (resp == JOptionPane.YES_OPTION) {

                try (Connection conn = Conexao.conectar()) {

                    if (conn == null) throw new Exception("Falha ao conectar ao banco!");

                    String sql = "UPDATE produtos SET quantidade = quantidade - ? WHERE id = ?";
                    PreparedStatement ps = conn.prepareStatement(sql);

                    for (ItemCompra item : itensComprados) {
                        for (int i = 0; i < table.getRowCount(); i++) {
                            if (table.getValueAt(i, 2).equals(item.getNome())) {
                                int id = (int) table.getValueAt(i, 1);
                                ps.setInt(1, item.getQuantidade());
                                ps.setInt(2, id);
                                ps.executeUpdate();
                            }
                        }
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao atualizar estoque: " + ex.getMessage());
                    return;
                }

                Cupom cupom = new Cupom(usuario, totalCompra, itensComprados);
                cupom.setVisible(true);
                this.dispose();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao finalizar compra: " + e.getMessage());
        }
    }

    private void atualizarTabela() {
        try (Connection conn = Conexao.conectar()) {

            if (conn == null) {
                throw new Exception("Não foi possível conectar ao banco!");
            }

            String sql = "SELECT * FROM produtos";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel modelo = (DefaultTableModel) table.getModel();
            modelo.setRowCount(0);

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(false);
                row.add(rs.getInt("id"));
                row.add(rs.getString("nome"));
                row.add(rs.getDouble("preco"));
                row.add(rs.getString("resumo"));
                row.add(rs.getInt("quantidade"));
                row.add(0);
                modelo.addRow(row);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar produtos: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Usuario teste = new Usuario("Ana Júlia", "12345678901");
                Compras frame = new Compras(teste);
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}