package Classes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import net.miginfocom.swing.MigLayout;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class Visualizar extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTable tabela;

    public Visualizar() {
        setTitle("Gerenciamento de Produtos - Administrador");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(700, 500));
        
        contentPane = new JPanel();
        contentPane.setBackground(new Color(208, 251, 253));
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(contentPane);
        
        // MIGLAYOUT: wrap 1 = 1 coluna vertical
        contentPane.setLayout(new MigLayout(
            "wrap 1, fill, insets 20",
            "[grow]",  // coluna única que cresce
            "[]15[grow]20[]"  // título, tabela (cresce), botões
        ));

        // ============= TÍTULO =============
        JLabel lblTitulo = new JLabel("Lista de Produtos Cadastrados");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
        contentPane.add(lblTitulo, "align center");

        // ============= TABELA =============
        tabela = new JTable();
        tabela.setFont(new Font("Tahoma", Font.PLAIN, 12));
        tabela.setRowHeight(25);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        tabela.setModel(new DefaultTableModel(
            new Object[][] {},
            new String[]{"ID", "Produto", "Preço", "Resumo", "Quantidade"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabela não editável diretamente
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabela);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY), 
            "Produtos"
        ));
        contentPane.add(scrollPane, "grow, height 100%");

        // ============= PAINEL DE BOTÕES =============
        JPanel panelBotoes = new JPanel(new MigLayout(
            "insets 0, fill", 
            "[grow][grow][grow][grow]",  // 4 botões com tamanho igual
            ""
        ));
        panelBotoes.setBackground(new Color(208, 251, 253));

        JButton btnAdicionar = new JButton("Adicionar");
        btnAdicionar.setBackground(new Color(128, 255, 128));
        btnAdicionar.setFont(new Font("Tahoma", Font.BOLD, 13));
        panelBotoes.add(btnAdicionar, "growx, height 40px");

        JButton btnEditar = new JButton("Editar");
        btnEditar.setBackground(new Color(255, 220, 100));
        btnEditar.setFont(new Font("Tahoma", Font.PLAIN, 13));
        panelBotoes.add(btnEditar, "growx, height 40px");

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.setBackground(new Color(255, 150, 150));
        btnExcluir.setFont(new Font("Tahoma", Font.PLAIN, 13));
        panelBotoes.add(btnExcluir, "growx, height 40px");

        JButton sairAdm = new JButton("Sair");
        sairAdm.setBackground(new Color(200, 200, 200));
        sairAdm.setFont(new Font("Tahoma", Font.PLAIN, 13));
        panelBotoes.add(sairAdm, "growx, height 40px");

        contentPane.add(panelBotoes, "growx");

        // ============= EVENTOS DOS BOTÕES =============
        sairAdm.addActionListener(e -> {
            int resposta = JOptionPane.showConfirmDialog(
                this, 
                "Deseja realmente sair?", 
                "Confirmar Saída", 
                JOptionPane.YES_NO_OPTION
            );
            if (resposta == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        // --------------------------- ADICIONAR ------------------------------
        btnAdicionar.addActionListener(e -> {
            try {
                // Criar painel de entrada personalizado
                JPanel panel = new JPanel(new MigLayout("wrap 2", "[right]10[grow, fill]"));
                
                panel.add(new JLabel("Nome do Produto:"));
                JTextField txtNome = new JTextField(20);
                panel.add(txtNome);
                
                panel.add(new JLabel("Preço:"));
                JTextField txtPreco = new JTextField(20);
                panel.add(txtPreco);
                
                panel.add(new JLabel("Resumo:"));
                JTextField txtResumo = new JTextField(20);
                panel.add(txtResumo);
                
                panel.add(new JLabel("Quantidade:"));
                JTextField txtQuantidade = new JTextField(20);
                panel.add(txtQuantidade);

                int result = JOptionPane.showConfirmDialog(
                    this, panel, "Adicionar Novo Produto", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
                );

                if (result != JOptionPane.OK_OPTION) return;

                String nome = txtNome.getText().trim();
                if (nome.isEmpty())
                    throw new IllegalArgumentException("O nome não pode estar vazio.");

                String precoStr = txtPreco.getText().trim();
                if (precoStr.isEmpty())
                    throw new IllegalArgumentException("Preço não pode estar vazio.");

                double preco;
                try {
                    preco = Double.parseDouble(precoStr);
                    if (preco < 0) throw new IllegalArgumentException("Preço não pode ser negativo.");
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Preço precisa ser um número válido.");
                }

                String resumo = txtResumo.getText().trim();

                String quantidadeStr = txtQuantidade.getText().trim();
                if (quantidadeStr.isEmpty())
                    throw new IllegalArgumentException("Quantidade não pode estar vazia.");

                int quantidade;
                try {
                    quantidade = Integer.parseInt(quantidadeStr);
                    if (quantidade < 0) throw new IllegalArgumentException("Quantidade não pode ser negativa.");
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Quantidade deve ser um número inteiro.");
                }

                Connection conn = Conexao.conectar();
                if (conn == null) throw new SQLException("Falha na conexão com o banco.");

                String sql = "INSERT INTO produtos (nome, preco, resumo, quantidade) VALUES (?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, nome);
                ps.setDouble(2, preco);
                ps.setString(3, resumo);
                ps.setInt(4, quantidade);
                ps.executeUpdate();
                conn.close();

                atualizarTabela();
                JOptionPane.showMessageDialog(this, "Produto adicionado com sucesso!");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao adicionar: " + ex.getMessage(), 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // ------------------------------ EDITAR ------------------------------
        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                JOptionPane.showMessageDialog(this, "Selecione um produto para editar!");
                return;
            }

            try {
                int id = (int) tabela.getValueAt(linha, 0);

                // Criar painel de edição
                JPanel panel = new JPanel(new MigLayout("wrap 2", "[right]10[grow, fill]"));
                
                panel.add(new JLabel("Nome do Produto:"));
                JTextField txtNome = new JTextField(tabela.getValueAt(linha, 1).toString(), 20);
                panel.add(txtNome);
                
                panel.add(new JLabel("Preço:"));
                JTextField txtPreco = new JTextField(tabela.getValueAt(linha, 2).toString(), 20);
                panel.add(txtPreco);
                
                panel.add(new JLabel("Resumo:"));
                JTextField txtResumo = new JTextField(tabela.getValueAt(linha, 3).toString(), 20);
                panel.add(txtResumo);
                
                panel.add(new JLabel("Quantidade:"));
                JTextField txtQuantidade = new JTextField(tabela.getValueAt(linha, 4).toString(), 20);
                panel.add(txtQuantidade);

                int result = JOptionPane.showConfirmDialog(
                    this, panel, "Editar Produto", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
                );

                if (result != JOptionPane.OK_OPTION) return;

                String nome = txtNome.getText().trim();
                if (nome.isEmpty())
                    throw new IllegalArgumentException("O nome não pode estar vazio.");

                String precoStr = txtPreco.getText().trim();
                if (precoStr.isEmpty())
                    throw new IllegalArgumentException("Preço não pode estar vazio.");

                double preco;
                try {
                    preco = Double.parseDouble(precoStr);
                    if (preco < 0) throw new IllegalArgumentException("Preço não pode ser negativo.");
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Preço inválido.");
                }

                String resumo = txtResumo.getText().trim();

                String quantidadeStr = txtQuantidade.getText().trim();
                if (quantidadeStr.isEmpty())
                    throw new IllegalArgumentException("Quantidade não pode estar vazia.");

                int quantidade;
                try {
                    quantidade = Integer.parseInt(quantidadeStr);
                    if (quantidade < 0) throw new IllegalArgumentException("Quantidade não pode ser negativa.");
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Quantidade inválida.");
                }

                Connection conn = Conexao.conectar();
                if (conn == null) throw new SQLException("Falha na conexão com o banco.");

                String sql = "UPDATE produtos SET nome=?, preco=?, resumo=?, quantidade=? WHERE id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, nome);
                ps.setDouble(2, preco);
                ps.setString(3, resumo);
                ps.setInt(4, quantidade);
                ps.setInt(5, id);
                ps.executeUpdate();
                conn.close();

                atualizarTabela();
                JOptionPane.showMessageDialog(this, "Produto editado com sucesso!");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao editar: " + ex.getMessage(), 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // ------------------------------ EXCLUIR ------------------------------
        btnExcluir.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) {
                JOptionPane.showMessageDialog(this, "Selecione um produto para excluir!");
                return;
            }

            try {
                int id = (int) tabela.getValueAt(linha, 0);
                String nomeProduto = (String) tabela.getValueAt(linha, 1);

                int confirm = JOptionPane.showConfirmDialog(this,
                    "Tem certeza que deseja excluir o produto:\n" + nomeProduto + "?",
                    "Confirmação de Exclusão",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

                if (confirm != JOptionPane.YES_OPTION) return;

                Connection conn = Conexao.conectar();
                if (conn == null) throw new SQLException("Falha na conexão com o banco.");

                String sql = "DELETE FROM produtos WHERE id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, id);
                ps.executeUpdate();
                conn.close();

                atualizarTabela();
                JOptionPane.showMessageDialog(this, "Produto excluído com sucesso!");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir: " + ex.getMessage(), 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Carregar produtos
        atualizarTabela();
        
        pack();
        setLocationRelativeTo(null);
    }

    // ---------------------------- ATUALIZAR TABELA --------------------------
    private void atualizarTabela() {
        try {
            Connection conn = Conexao.conectar();
            if (conn == null) throw new SQLException("Erro na conexão.");

            String sql = "SELECT * FROM produtos";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
            modelo.setRowCount(0);

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("nome"));
                row.add(rs.getDouble("preco"));
                row.add(rs.getString("resumo"));
                row.add(rs.getInt("quantidade"));
                modelo.addRow(row);
            }

            conn.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar tabela: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Visualizar frame = new Visualizar();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}