package Classes;

import java.awt.EventQueue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import net.miginfocom.swing.MigLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Login extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField NomeF;
    private JTextField CPFF;
    private JPasswordField senhaLog;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Login frame = new Login();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Erro ao iniciar o sistema: " + e.getMessage());
            }
        });
    }

    public Login() {
        setBackground(new Color(208, 251, 253));
        setIconImage(Toolkit.getDefaultToolkit().getImage("C:\\Users\\Master\\Downloads\\pngtree-red-3d-heart-png-image_2569975.png"));
        setTitle("Mercadinho - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(400, 400));
        
        contentPane = new JPanel();
        contentPane.setBackground(new Color(215, 245, 255));
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(contentPane);
        
        // MIGLAYOUT: wrap 2 = 2 colunas, fill = preenche tudo
        contentPane.setLayout(new MigLayout(
            "wrap 2, fill, insets 20",
            "[100px][grow]",  // coluna 1: 100px fixo, coluna 2: cresce
            "[]5[]20[]15[]15[]15[]20[]15[]20[]"  // linhas com espaçamentos
        ));

        // ============= TÍTULO =============
        JLabel lblTitulo = new JLabel("Login");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 24));
        contentPane.add(lblTitulo, "span 2, align center");

        JLabel lblSubtitulo = new JLabel("Insira seus dados:");
        lblSubtitulo.setFont(new Font("Tahoma", Font.PLAIN, 13));
        contentPane.add(lblSubtitulo, "span 2, align center");

        // ============= NOME =============
        JLabel lblNome = new JLabel("Nome:");
        lblNome.setFont(new Font("Tahoma", Font.PLAIN, 14));
        contentPane.add(lblNome, "align right");

        NomeF = new JTextField();
        contentPane.add(NomeF, "growx");

        // ============= CPF =============
        JLabel lblCpf = new JLabel("CPF:");
        lblCpf.setFont(new Font("Tahoma", Font.PLAIN, 14));
        contentPane.add(lblCpf, "align right");

        CPFF = new JTextField();
        contentPane.add(CPFF, "growx");

        // ============= SENHA =============
        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setFont(new Font("Tahoma", Font.PLAIN, 14));
        contentPane.add(lblSenha, "align right");

        senhaLog = new JPasswordField();
        contentPane.add(senhaLog, "growx");

        // ============= TIPO DE USUÁRIO =============
        JLabel lblTipo = new JLabel("Sou:");
        lblTipo.setFont(new Font("Tahoma", Font.BOLD, 14));
        contentPane.add(lblTipo, "align right");

        JPanel panelRadio = new JPanel(new MigLayout("insets 0", "[]20[]", ""));
        panelRadio.setBackground(new Color(215, 245, 255));
        
        JRadioButton AdmR = new JRadioButton("Administrador");
        AdmR.setBackground(new Color(215, 245, 255));
        AdmR.setFont(new Font("Tahoma", Font.PLAIN, 13));
        panelRadio.add(AdmR);

        JRadioButton UsuarioR = new JRadioButton("Cliente");
        UsuarioR.setFont(new Font("Tahoma", Font.PLAIN, 13));
        UsuarioR.setBackground(new Color(215, 245, 255));
        panelRadio.add(UsuarioR);

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(AdmR);
        grupo.add(UsuarioR);

        contentPane.add(panelRadio, "growx");

        // ============= BOTÕES =============
        JPanel panelBotoes = new JPanel(new MigLayout("insets 0, fill", "[grow][grow]", ""));
        panelBotoes.setBackground(new Color(215, 245, 255));

        JButton EntrarButton = new JButton("Entrar");
        EntrarButton.setBackground(new Color(136, 236, 125));
        EntrarButton.setFont(new Font("Tahoma", Font.BOLD, 13));
        panelBotoes.add(EntrarButton, "growx, height 35px");

        EntrarButton.addActionListener(e -> {
            try {
                String nome = NomeF.getText().trim();
                String CPF = CPFF.getText().trim();
                String senhaDigitada = new String(senhaLog.getPassword());
                String tipo = AdmR.isSelected() ? "Administrador" : UsuarioR.isSelected() ? "Cliente" : "";

                if (nome.isEmpty())
                    throw new IllegalArgumentException("O nome não pode estar vazio!");

                if (CPF.isEmpty())
                    throw new IllegalArgumentException("O CPF não pode estar vazio!");

                if (!CPF.matches("\\d+"))
                    throw new NumberFormatException("O CPF deve conter apenas números!");

                if (CPF.length() != 11)
                    throw new IllegalArgumentException("O CPF deve ter 11 dígitos!");

                if (senhaDigitada.isEmpty())
                    throw new IllegalArgumentException("A senha não pode estar vazia!");

                if (tipo.isEmpty())
                    throw new IllegalStateException("Selecione se você é Administrador ou Cliente!");

                try (Connection conn = Conexao.conectar()) {
                    if (conn == null)
                        throw new NullPointerException("Não foi possível conectar ao banco de dados.");

                    String sql = "SELECT * FROM usuarios WHERE nome=? AND cpf=? AND tipo=? AND senha=?";
                    PreparedStatement ps = conn.prepareStatement(sql);

                    ps.setString(1, nome);
                    ps.setString(2, CPF);
                    ps.setString(3, tipo);
                    ps.setString(4, senhaDigitada);

                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        Usuario usuario = new Usuario(nome, CPF);
                        JOptionPane.showMessageDialog(null, "Login realizado com sucesso!");

                        if (tipo.equals("Administrador")) {
                            new Visualizar().setVisible(true);
                        } else {
                            new Compras(usuario).setVisible(true);
                        }

                        dispose();

                    } else {
                        throw new Exception("Usuário não encontrado ou dados incorretos!");
                    }
                }

            } catch (NumberFormatException exNum) {
                JOptionPane.showMessageDialog(null, "Erro: " + exNum.getMessage());

            } catch (IllegalArgumentException exArgs) {
                JOptionPane.showMessageDialog(null, "Erro: " + exArgs.getMessage());

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro inesperado: " + ex.getMessage());

            } finally {
                System.out.println("Tentativa de login finalizada.");
            }
        });

        JButton voltarLogin = new JButton("Voltar");
        voltarLogin.setBackground(new Color(255, 149, 149));
        voltarLogin.setFont(new Font("Tahoma", Font.PLAIN, 13));
        panelBotoes.add(voltarLogin, "growx, height 35px");

        voltarLogin.addActionListener(e -> {
            try {
                Cadastro telaCadastro = new Cadastro();
                telaCadastro.setVisible(true);
                this.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao abrir tela de cadastro: " + ex.getMessage());
            }
        });

        contentPane.add(panelBotoes, "span 2, growx, gaptop 10");

        pack();
        setLocationRelativeTo(null);
    }
}