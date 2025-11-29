package Classes;

import java.awt.EventQueue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import net.miginfocom.swing.MigLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Cadastro extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField CdNome;
    private JTextField CdCpf;
    private JPasswordField CdCrie;
    private JPasswordField CdConfirme;

    public Cadastro() {
        setTitle("CADASTRO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(450, 400));
        
        contentPane = new JPanel();
        contentPane.setBackground(new Color(191, 255, 255));
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(contentPane);
        
        contentPane.setLayout(new MigLayout(
            "wrap 2, fill, insets 20",
            "[120px][grow]",  
            "[]15[]5[]15[]15[]15[]15[]20[]15[]15[]"  
        ));

        JLabel lblTitulo = new JLabel("Faça seu cadastro!");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
        contentPane.add(lblTitulo, "span 2, align center");

        JLabel lblSubtitulo = new JLabel("Preencha todos os campos");
        lblSubtitulo.setFont(new Font("Tahoma", Font.PLAIN, 12));
        contentPane.add(lblSubtitulo, "span 2, align center");

        JLabel lblNome = new JLabel("Nome:");
        lblNome.setFont(new Font("Tahoma", Font.PLAIN, 14));
        contentPane.add(lblNome, "align right");

        CdNome = new JTextField();
        contentPane.add(CdNome, "growx");

        JLabel lblCpf = new JLabel("CPF:");
        lblCpf.setFont(new Font("Tahoma", Font.PLAIN, 14));
        contentPane.add(lblCpf, "align right");

        CdCpf = new JTextField();
        CdCpf.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar())) e.consume();
            }
        });
        contentPane.add(CdCpf, "growx");

        JLabel lblSenha = new JLabel("Crie sua senha:");
        lblSenha.setFont(new Font("Tahoma", Font.PLAIN, 14));
        contentPane.add(lblSenha, "align right");

        CdCrie = new JPasswordField();
        contentPane.add(CdCrie, "growx");

        JLabel lblConfirme = new JLabel("Confirme a senha:");
        lblConfirme.setFont(new Font("Tahoma", Font.PLAIN, 14));
        contentPane.add(lblConfirme, "align right");

        CdConfirme = new JPasswordField();
        contentPane.add(CdConfirme, "growx");

        JLabel lblTipo = new JLabel("Sou:");
        lblTipo.setFont(new Font("Tahoma", Font.BOLD, 14));
        contentPane.add(lblTipo, "align right");

        JPanel panelRadio = new JPanel(new MigLayout("insets 0", "[]20[]", ""));
        panelRadio.setBackground(new Color(191, 255, 255));
        
        JRadioButton RadioCliente = new JRadioButton("Cliente");
        RadioCliente.setBackground(new Color(191, 255, 255));
        RadioCliente.setFont(new Font("Tahoma", Font.PLAIN, 13));
        panelRadio.add(RadioCliente);

        JRadioButton RadioAdm = new JRadioButton("Administrador");
        RadioAdm.setBackground(new Color(191, 255, 255));
        RadioAdm.setFont(new Font("Tahoma", Font.PLAIN, 13));
        panelRadio.add(RadioAdm);

        ButtonGroup grupoRadio = new ButtonGroup();
        grupoRadio.add(RadioAdm);
        grupoRadio.add(RadioCliente);

        contentPane.add(panelRadio, "growx");

        JButton ButtonCadastrar = new JButton("CADASTRAR");
        ButtonCadastrar.setBackground(new Color(187, 255, 119));
        ButtonCadastrar.setFont(new Font("Tahoma", Font.BOLD, 13));
        contentPane.add(ButtonCadastrar, "span 2, growx, height 35px");

        ButtonCadastrar.addActionListener(e -> {
            try {
                String nome = validarNome(CdNome.getText().trim());
                String cpf = validarCpf(CdCpf.getText().trim());
                String senha = validarSenha(new String(CdCrie.getPassword()));
                String confirma = new String(CdConfirme.getPassword());

                if (!senha.equals(confirma))
                    throw new Exception("As senhas não coincidem!");

                String tipo;
                if (RadioCliente.isSelected()) tipo = "Cliente";
                else if (RadioAdm.isSelected()) tipo = "Administrador";
                else throw new Exception("Selecione se é Administrador ou Cliente.");

                try {
                    java.sql.Connection conn = Conexao.conectar();
                    if (conn == null) throw new Exception("Falha ao conectar ao banco!");

                    String sql = "INSERT INTO usuarios (nome, cpf, senha, tipo) VALUES (?, ?, ?, ?)";
                    java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, nome);
                    ps.setString(2, cpf);
                    ps.setString(3, senha);
                    ps.setString(4, tipo);

                    ps.executeUpdate();
                    conn.close();

                    JOptionPane.showMessageDialog(this, "Cadastro realizado com sucesso!");
                    this.dispose();
                    new Login().setVisible(true);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao salvar no banco: " + ex.getMessage());
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        JButton ButtonJaTenho = new JButton("JÁ TENHO CONTA");
        ButtonJaTenho.setBackground(new Color(255, 200, 150));
        ButtonJaTenho.setFont(new Font("Tahoma", Font.PLAIN, 12));
        contentPane.add(ButtonJaTenho, "span 2, growx, height 30px");

        ButtonJaTenho.addActionListener(e -> {
            new Login().setVisible(true);
            this.dispose();
        });

        pack();
        setLocationRelativeTo(null);
    }

    private String validarNome(String nome) throws Exception {
        if (nome.isEmpty()) throw new Exception("O nome não pode estar vazio.");
        if (!nome.matches("[\\p{L} ]+"))
            throw new Exception("Nome inválido. Apenas letras são permitidas.");
        return nome;
    }

    private String validarCpf(String cpf) throws Exception {
        if (!cpf.matches("\\d{11}"))
            throw new Exception("CPF deve ter exatamente 11 números.");
        return cpf;
    }

    private String validarSenha(String senha) throws Exception {
        if (senha.length() < 6)
            throw new Exception("A senha deve ter pelo menos 6 caracteres.");
        return senha;
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Cadastro frame = new Cadastro();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}