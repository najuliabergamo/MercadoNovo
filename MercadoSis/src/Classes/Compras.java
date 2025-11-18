package Classes;

import java.awt.EventQueue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.TableModelListener;
import java.awt.Color;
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

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 600, 500);
        contentPane = new JPanel();
        contentPane.setBackground(new Color(208, 251, 253));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblNewLabel = new JLabel("Boas Compras!");
        lblNewLabel.setFont(new Font("Tahoma", Font.BOLD | Font.ITALIC, 20));
        lblNewLabel.setBounds(220, 10, 200, 30);
        contentPane.add(lblNewLabel);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(10, 50, 560, 180);
        contentPane.add(scrollPane);

        table = new JTable();
        scrollPane.setViewportView(table);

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

        carrinhoArea = new JTextArea();
        carrinhoArea.setEditable(false);
        JScrollPane carrinhoScroll = new JScrollPane(carrinhoArea);
        carrinhoScroll.setBounds(10, 240, 560, 150);
        contentPane.add(carrinhoScroll);
        
        JLabel lblSeuCarrinho = new JLabel("Seu carrinho");
        lblSeuCarrinho.setFont(new Font("Tahoma", Font.BOLD | Font.ITALIC, 20));
        carrinhoScroll.setColumnHeaderView(lblSeuCarrinho);

        JButton btnComprar = new JButton("Comprar");
        btnComprar.setBackground(new Color(128, 255, 128));
        btnComprar.setBounds(60, 410, 120, 30);
        contentPane.add(btnComprar);

        JButton btnVoltar = new JButton("Voltar");
        btnVoltar.setBackground(new Color(255, 150, 150));
        btnVoltar.setBounds(240, 410, 120, 30);
        contentPane.add(btnVoltar);

        JButton btnSair = new JButton("Sair");
        btnSair.setBackground(new Color(255, 100, 100));
        btnSair.setBounds(420, 410, 120, 30);
        contentPane.add(btnSair);

        btnVoltar.addActionListener(e -> {
            Login l = new Login();
            l.setVisible(true);
            this.dispose();
        });

        btnSair.addActionListener(e -> System.exit(0));

        atualizarTabela();

        table.getModel().addTableModelListener(e -> atualizarCarrinho());

        btnComprar.addActionListener(e -> realizarCompra());
    }

    private void atualizarCarrinho() {
        StringBuilder sb = new StringBuilder();
        double total = 0.0;

        for (int i = 0; i < table.getRowCount(); i++) {
            Boolean selecionado = (Boolean) table.getValueAt(i, 0);
            if (selecionado != null && selecionado) {
                String nome = (String) table.getValueAt(i, 2);
                double preco = (double) table.getValueAt(i, 3);
                Object qtdObj = table.getValueAt(i, 6);
                int qtd = (qtdObj != null) ? (int) qtdObj : 0;
                double subtotal = preco * qtd;
                sb.append(nome).append(" x").append(qtd)
                  .append(" = R$ ").append(String.format("%.2f", subtotal)).append("\n");
                total += subtotal;
            }
        }

        sb.append("\nTOTAL: R$ ").append(String.format("%.2f", total));
        carrinhoArea.setText(sb.toString());
    }

    private void realizarCompra() {
        List<ItemCompra> itensComprados = new ArrayList<>();
        double totalCompra = 0.0;
        boolean algumSelecionado = false;

        for (int i = 0; i < table.getRowCount(); i++) {
            Boolean selecionado = (Boolean) table.getValueAt(i, 0);
            if (selecionado == null || !selecionado) continue;

            algumSelecionado = true;

            String nome = (String) table.getValueAt(i, 2);
            double preco = (double) table.getValueAt(i, 3);
            int estoque = (int) table.getValueAt(i, 5);
            Object qtdObj = table.getValueAt(i, 6);

            if (qtdObj == null) {
                JOptionPane.showMessageDialog(this, "Informe a quantidade desejada!");
                return;
            }

            int qtdDesejada = (int) qtdObj;
            if (qtdDesejada <= 0) {
                JOptionPane.showMessageDialog(this, "Quantidade inválida!");
                return;
            }
            if (qtdDesejada > estoque) {
                JOptionPane.showMessageDialog(this, "Quantidade solicitada maior que o estoque!");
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
                ex.printStackTrace();
            }

            Cupom cupom = new Cupom(usuario, totalCompra, itensComprados);
            cupom.setVisible(true);
            this.dispose();
        }
    }

    private void atualizarTabela() {
        try (Connection conn = Conexao.conectar()) {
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
            e.printStackTrace();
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
