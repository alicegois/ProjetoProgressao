package window;

import persistence.UsuarioDAO;
import model.Usuario; // Assumindo a existência da classe model.Usuario

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel; // CORRIGIDO: Deve estender JPanel, não JFrame
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Font;

// TelaLogin: JPanel responsável pela autenticação do usuário.
// - Apresenta campos para e‑mail e senha e botões de Login, Limpar e Voltar
// - Consulta UsuarioDAO.buscarPorEmail(email) para localizar usuário e compara a senha
// - Observação de segurança: a comparação atual usa texto plano; em produção use hashing seguro (bcrypt/argon2)
public class TelaLogin extends JPanel { 

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
	private JTextField txtEmail;
	private JPasswordField passwordField;

	// Construtor: recebe a janela principal para poder trocar telas
	public TelaLogin(JanelaPrincipal parent) {
        this.parentFrame = parent;
        
        setBorder(new EmptyBorder(5, 5, 5, 5));
        GridBagLayout gbl_contentPane = new GridBagLayout();
        gbl_contentPane.columnWidths = new int[]{0, 0, 0, 0, 0, 0, 0, 0};
        gbl_contentPane.rowHeights = new int[]{0, 0, 0, 0, 0, 0};
        gbl_contentPane.columnWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE};
        gbl_contentPane.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
        setLayout(gbl_contentPane);
        
        // Título
        JLabel lblTitulo = new JLabel("LOGIN NO SISTEMA");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        GridBagConstraints gbc_lblTitulo = new GridBagConstraints();
        gbc_lblTitulo.gridx = 5; gbc_lblTitulo.gridy = 0; gbc_lblTitulo.insets = new Insets(15, 0, 15, 5);
        add(lblTitulo, gbc_lblTitulo);
        
        // E-mail
        JLabel lblNewLabelEmailLogin = new JLabel("E-mail:");
        GridBagConstraints gbc_lblNewLabelEmailLogin = new GridBagConstraints();
        gbc_lblNewLabelEmailLogin.insets = new Insets(0, 0, 5, 5);
        gbc_lblNewLabelEmailLogin.anchor = GridBagConstraints.EAST;
        gbc_lblNewLabelEmailLogin.gridx = 4;
        gbc_lblNewLabelEmailLogin.gridy = 1;
        add(lblNewLabelEmailLogin, gbc_lblNewLabelEmailLogin);
        
        txtEmail = new JTextField();
        txtEmail.setText("");
        GridBagConstraints gbc_txtEmail = new GridBagConstraints();
        gbc_txtEmail.insets = new Insets(0, 0, 5, 5);
        gbc_txtEmail.fill = GridBagConstraints.HORIZONTAL;
        gbc_txtEmail.gridx = 5;
        gbc_txtEmail.gridy = 1;
        add(txtEmail, gbc_txtEmail);
        txtEmail.setColumns(15);
        
        // Senha
        JLabel lblNewLabelSenhaLogin = new JLabel("Senha:");
        GridBagConstraints gbc_lblNewLabelSenhaLogin = new GridBagConstraints();
        gbc_lblNewLabelSenhaLogin.anchor = GridBagConstraints.EAST;
        gbc_lblNewLabelSenhaLogin.insets = new Insets(0, 0, 5, 5);
        gbc_lblNewLabelSenhaLogin.gridx = 4;
        gbc_lblNewLabelSenhaLogin.gridy = 2;
        add(lblNewLabelSenhaLogin, gbc_lblNewLabelSenhaLogin);
        
        passwordField = new JPasswordField();
        GridBagConstraints gbc_passwordField = new GridBagConstraints();
        gbc_passwordField.insets = new Insets(0, 0, 5, 5);
        gbc_passwordField.fill = GridBagConstraints.HORIZONTAL;
        gbc_passwordField.gridx = 5;
        gbc_passwordField.gridy = 2;
        add(passwordField, gbc_passwordField);
        
        // Botões
        JButton btnLogin = new JButton("LOGIN");
        JButton btnLimpar = new JButton("LIMPAR");
        JButton btnVoltar = new JButton("VOLTAR");
        
        JPanel pnlBotoes = new JPanel();
        pnlBotoes.add(btnLogin);
        pnlBotoes.add(btnLimpar);
        pnlBotoes.add(btnVoltar);
        
        GridBagConstraints gbc_pnlBotoes = new GridBagConstraints();
        gbc_pnlBotoes.insets = new Insets(10, 0, 0, 5);
        gbc_pnlBotoes.gridx = 5;
        gbc_pnlBotoes.gridy = 3;
        add(pnlBotoes, gbc_pnlBotoes);
        
        // --- LÓGICA FUNCIONAL ---
        
        // 1. Ação Login: busca usuário por email e compara a senha informada
        btnLogin.addActionListener(e -> {
            String email = txtEmail.getText();
            String senhaDigitada = new String(passwordField.getPassword());

            if (email.isEmpty() || senhaDigitada.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe e-mail e senha.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                UsuarioDAO dao = new UsuarioDAO();
                Optional<Usuario> usuarioOpt = dao.buscarPorEmail(email);

                if (usuarioOpt.isPresent()) {
                    Usuario usuario = usuarioOpt.get();
                    // NOTA: Em um app real, compare o hash da senha em vez de texto plano
                    if (usuario.getSenha().equals(senhaDigitada)) { 
                        JOptionPane.showMessageDialog(this, "Login efetuado com sucesso!\nBem-vindo(a), " + usuario.getNome(), "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                        parentFrame.trocarTela(new JPanel()); // Tela inicial após login
                        // Aqui seria necessário armazenar o usuário logado no contexto da aplicação
                    } else {
                        JOptionPane.showMessageDialog(this, "Senha incorreta.", "Erro", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Usuário não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro de comunicação com o banco: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 2. Ação Limpar: limpa campos de entrada
        btnLimpar.addActionListener(e -> {
            txtEmail.setText("");
            passwordField.setText("");
        });
        
        // 3. Ação Voltar: retorna a tela principal
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));

	}

}