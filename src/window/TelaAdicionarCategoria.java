package window;

import persistence.CategoriaDAO;
import model.Categoria; // Assumindo a existência da classe model.Categoria

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TelaAdicionarCategoria extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtNomeCategoria;
    private JTextArea txtDescricao;

	public TelaAdicionarCategoria(JanelaPrincipal parent) {
        this.parentFrame = parent;
        
		setLayout(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        JLabel lblTitulo = new JLabel("ADICIONAR NOVA CATEGORIA");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(lblTitulo, gbc);

        // Nome
		gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Nome:"), gbc);
        txtNomeCategoria = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        add(txtNomeCategoria, gbc);

        // Botões
        JButton btnSalvar = new JButton("SALVAR");
        JButton btnLimpar = new JButton("LIMPAR");
        JButton btnVoltar = new JButton("VOLTAR");
        
        JPanel pnlBotoes = new JPanel();
        pnlBotoes.add(btnSalvar);
        pnlBotoes.add(btnLimpar);
        pnlBotoes.add(btnVoltar);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(pnlBotoes, gbc);
        
        // --- LÓGICA FUNCIONAL ---
        
        // 1. Ação Salvar
        btnSalvar.addActionListener(e -> {
            String nome = txtNomeCategoria.getText().trim();
            
            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "O campo 'Nome' é obrigatório.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Verifica se a categoria já existe (usando o Helper do DAO)
                if (new CategoriaDAO().buscarPorNomeExato(nome).isPresent()) {
                    JOptionPane.showMessageDialog(this, "Categoria com este nome já existe.", "Erro", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Cria e persiste o objeto Categoria
                Categoria novaCategoria = new Categoria();
                novaCategoria.setNome(nome);
                
                new CategoriaDAO().criar(novaCategoria);
                
                JOptionPane.showMessageDialog(this, "Categoria cadastrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                
                // Limpa os campos após o sucesso
                txtNomeCategoria.setText("");
                txtDescricao.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao salvar categoria: " + ex.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 2. Ação Limpar
        btnLimpar.addActionListener(e -> {
            txtNomeCategoria.setText("");
            txtDescricao.setText("");
        });
        
        // 3. Ação Voltar
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
}