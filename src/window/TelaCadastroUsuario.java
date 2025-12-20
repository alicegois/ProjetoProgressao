package window;

import persistence.UsuarioDAO;
import model.Usuario; // Assumindo a existência da classe model.Usuario

import javax.swing.*;
import java.awt.*;

// TelaCadastroUsuario: painel para cadastrar novos usuários no sistema.
// - Valida campos obrigatórios (nome, email, senha)
// - Possui confirmação de senha para evitar digitação incorreta
// - Verifica se o email já está cadastrado (UsuarioDAO.buscarPorEmail)
// - Persiste o usuário via UsuarioDAO.criar
// Observação de segurança: as senhas são armazenadas em texto plano nesta versão;
// recomenda-se aplicar hash (bcrypt/argon2) antes de persistir em produção.
public class TelaCadastroUsuario extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
	private JTextField textFieldNomeNovoUsuario;
	private JTextField txtEmail;
	private JPasswordField passwordField;
    private JPasswordField passwordFieldConfirma; // Adicionado campo de confirmação

    // O construtor deve receber a JanelaPrincipal (parent)
    public TelaCadastroUsuario(JanelaPrincipal parent) { 
        this.parentFrame = parent;
        
        GridBagLayout gridBagLayout = new GridBagLayout();
        gridBagLayout.columnWidths = new int[]{0, 0, 0, 0, 0, 0, 300, 0, 0};
        gridBagLayout.rowHeights = new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0};
        gridBagLayout.columnWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE};
        gridBagLayout.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
        setLayout(gridBagLayout);
        
        // Título
        JLabel lblTitulo = new JLabel("CADASTRO DE NOVO USUÁRIO");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        GridBagConstraints gbc_lblTitulo = new GridBagConstraints();
        gbc_lblTitulo.gridx = 6; gbc_lblTitulo.gridy = 1; gbc_lblTitulo.insets = new Insets(15, 0, 15, 5);
        add(lblTitulo, gbc_lblTitulo);

        // Nome
        JLabel lblNewLabelCadastroDeNovoUsuario = new JLabel("Nome:");
        GridBagConstraints gbc_lblNewLabelCadastroDeNovoUsuario = new GridBagConstraints();
        gbc_lblNewLabelCadastroDeNovoUsuario.anchor = GridBagConstraints.EAST;
        gbc_lblNewLabelCadastroDeNovoUsuario.insets = new Insets(0, 0, 5, 5);
        gbc_lblNewLabelCadastroDeNovoUsuario.gridx = 5;
        gbc_lblNewLabelCadastroDeNovoUsuario.gridy = 2;
        add(lblNewLabelCadastroDeNovoUsuario, gbc_lblNewLabelCadastroDeNovoUsuario);
        
        textFieldNomeNovoUsuario = new JTextField();
        textFieldNomeNovoUsuario.setText(""); // Removido o placeholder " nome"
        textFieldNomeNovoUsuario.setHorizontalAlignment(SwingConstants.LEFT);
        GridBagConstraints gbc_textFieldNomeNovoUsuario = new GridBagConstraints();
        gbc_textFieldNomeNovoUsuario.insets = new Insets(0, 0, 5, 5);
        gbc_textFieldNomeNovoUsuario.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldNomeNovoUsuario.gridx = 6;
        gbc_textFieldNomeNovoUsuario.gridy = 2;
        add(textFieldNomeNovoUsuario, gbc_textFieldNomeNovoUsuario);
        textFieldNomeNovoUsuario.setColumns(10);
        
        // E-mail
        JLabel lblNewLabelEmailCadastro = new JLabel("E-mail:");
        GridBagConstraints gbc_lblNewLabelEmailCadastro = new GridBagConstraints();
        gbc_lblNewLabelEmailCadastro.anchor = GridBagConstraints.EAST;
        gbc_lblNewLabelEmailCadastro.insets = new Insets(0, 0, 5, 5);
        gbc_lblNewLabelEmailCadastro.gridx = 5;
        gbc_lblNewLabelEmailCadastro.gridy = 3;
        add(lblNewLabelEmailCadastro, gbc_lblNewLabelEmailCadastro);
        
        txtEmail = new JTextField();
        txtEmail.setText(""); // Removido o placeholder "e-mail"
        GridBagConstraints gbc_txtEmail = new GridBagConstraints();
        gbc_txtEmail.insets = new Insets(0, 0, 5, 5);
        gbc_txtEmail.fill = GridBagConstraints.HORIZONTAL;
        gbc_txtEmail.gridx = 6;
        gbc_txtEmail.gridy = 3;
        add(txtEmail, gbc_txtEmail);
        txtEmail.setColumns(10);
        
        // Senha
        JLabel lblNewLabelSenhaCadastro = new JLabel("Senha:");
        GridBagConstraints gbc_lblNewLabelSenhaCadastro = new GridBagConstraints();
        gbc_lblNewLabelSenhaCadastro.anchor = GridBagConstraints.EAST;
        gbc_lblNewLabelSenhaCadastro.insets = new Insets(0, 0, 5, 5);
        gbc_lblNewLabelSenhaCadastro.gridx = 5;
        gbc_lblNewLabelSenhaCadastro.gridy = 4;
        add(lblNewLabelSenhaCadastro, gbc_lblNewLabelSenhaCadastro);
        
        passwordField = new JPasswordField();
        passwordField.setToolTipText("");
        GridBagConstraints gbc_passwordField = new GridBagConstraints();
        gbc_passwordField.insets = new Insets(0, 0, 5, 5);
        gbc_passwordField.fill = GridBagConstraints.HORIZONTAL;
        gbc_passwordField.gridx = 6;
        gbc_passwordField.gridy = 4;
        add(passwordField, gbc_passwordField);
        
        // Confirma Senha (Adicionado)
        JLabel lblConfirmaSenha = new JLabel("Confirme Senha:");
        GridBagConstraints gbc_lblConfirmaSenha = new GridBagConstraints();
        gbc_lblConfirmaSenha.anchor = GridBagConstraints.EAST;
        gbc_lblConfirmaSenha.insets = new Insets(0, 0, 5, 5);
        gbc_lblConfirmaSenha.gridx = 5;
        gbc_lblConfirmaSenha.gridy = 5;
        add(lblConfirmaSenha, gbc_lblConfirmaSenha);
        
        passwordFieldConfirma = new JPasswordField();
        GridBagConstraints gbc_passwordFieldConfirma = new GridBagConstraints();
        gbc_passwordFieldConfirma.insets = new Insets(0, 0, 5, 5);
        gbc_passwordFieldConfirma.fill = GridBagConstraints.HORIZONTAL;
        gbc_passwordFieldConfirma.gridx = 6;
        gbc_passwordFieldConfirma.gridy = 5;
        add(passwordFieldConfirma, gbc_passwordFieldConfirma);

        
        // Botões
        JButton btnCadastrar = new JButton("CADASTRAR");
        GridBagConstraints gbc_btnNewButton = new GridBagConstraints();
        gbc_btnNewButton.insets = new Insets(10, 0, 5, 5);
        gbc_btnNewButton.gridx = 6;
        gbc_btnNewButton.gridy = 6;
        add(btnCadastrar, gbc_btnNewButton);
        
        JButton btnCancelar = new JButton("CANCELAR");
        GridBagConstraints gbc_btnNewButton_1 = new GridBagConstraints();
        gbc_btnNewButton_1.insets = new Insets(0, 0, 0, 5);
        gbc_btnNewButton_1.gridx = 6;
        gbc_btnNewButton_1.gridy = 7;
        add(btnCancelar, gbc_btnNewButton_1);
        
        // --- LÓGICA FUNCIONAL ---
        
        // 1. Ação Cadastrar
        btnCadastrar.addActionListener(e -> {
            String nome = textFieldNomeNovoUsuario.getText();
            String email = txtEmail.getText();
            String senha = new String(passwordField.getPassword());
            String confirmaSenha = new String(passwordFieldConfirma.getPassword());
            
            if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!senha.equals(confirmaSenha)) {
                JOptionPane.showMessageDialog(this, "As senhas não coincidem.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Verifica se o e-mail já existe (usando o DAO fornecido)
            if (new UsuarioDAO().buscarPorEmail(email).isPresent()) {
                JOptionPane.showMessageDialog(this, "E-mail já cadastrado.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Cria e persiste o objeto Usuario
                Usuario novoUsuario = new Usuario();
                novoUsuario.setNome(nome);
                novoUsuario.setEmail(email);
                // NOTA: Em um app real, você deve criptografar a senha (hash)!
                novoUsuario.setSenha(senha); 
                
                new UsuarioDAO().criar(novoUsuario);
                
                JOptionPane.showMessageDialog(this, "Usuário cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                parentFrame.trocarTela(new JPanel()); // Volta para a tela inicial
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao cadastrar: " + ex.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 2. Ação Cancelar (Voltar)
        btnCancelar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
}