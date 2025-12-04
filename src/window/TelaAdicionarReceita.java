package window;

import persistence.CategoriaDAO;
import persistence.ReceitaDAO;
import model.Categoria;
import model.Receita;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class TelaAdicionarReceita extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtNomeReceita;
    private JComboBox<Categoria> cmbCategoria; // Tipo alterado para Categoria
    private JTextArea txtIngredientes;
    private JTextArea txtModoPreparo;

	public TelaAdicionarReceita(JanelaPrincipal parent) {
        this.parentFrame = parent;
        
		setLayout(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel lblTitulo = new JLabel("ADICIONAR NOVA RECEITA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(lblTitulo, gbc);

        // Nome
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Nome:"), gbc);
        txtNomeReceita = new JTextField(25);
        gbc.gridx = 1; gbc.gridy = 1; add(txtNomeReceita, gbc);

        // Categoria
        gbc.gridx = 0; gbc.gridy = 2; add(new JLabel("Categoria:"), gbc);
        cmbCategoria = new JComboBox<>();
        carregarCategorias(cmbCategoria); // Chama o método para popular
        gbc.gridx = 1; gbc.gridy = 2; add(cmbCategoria, gbc);
        
        // Ingredientes
        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.NORTHWEST; add(new JLabel("Ingredientes:"), gbc);
        txtIngredientes = new JTextArea(6, 25);
        JScrollPane scrollIngredientes = new JScrollPane(txtIngredientes);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weighty = 0.5; gbc.fill = GridBagConstraints.BOTH; add(scrollIngredientes, gbc);
        gbc.weighty = 0; gbc.anchor = GridBagConstraints.CENTER; gbc.fill = GridBagConstraints.HORIZONTAL;

        // Modo de Preparo
        gbc.gridx = 0; gbc.gridy = 4; gbc.anchor = GridBagConstraints.NORTHWEST; add(new JLabel("Modo de Preparo:"), gbc);
        txtModoPreparo = new JTextArea(8, 25);
        JScrollPane scrollPreparo = new JScrollPane(txtModoPreparo);
        gbc.gridx = 1; gbc.gridy = 4; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH; add(scrollPreparo, gbc);
        gbc.weighty = 0; gbc.fill = GridBagConstraints.HORIZONTAL;

        // Botões
        JButton btnSalvar = new JButton("SALVAR RECEITA");
        JButton btnLimpar = new JButton("LIMPAR");
        JButton btnVoltar = new JButton("VOLTAR");
        
        JPanel pnlBotoes = new JPanel();
        pnlBotoes.add(btnSalvar);
        pnlBotoes.add(btnLimpar);
        pnlBotoes.add(btnVoltar);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        add(pnlBotoes, gbc);
        
        // --- LÓGICA FUNCIONAL ---
        btnSalvar.addActionListener(e -> salvarReceita());
        btnLimpar.addActionListener(e -> limparCampos());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
    
    private void carregarCategorias(JComboBox<Categoria> cmb) {
        cmb.removeAllItems();
        try {
            List<Categoria> categorias = new CategoriaDAO().buscarTodos();
            if (categorias != null && !categorias.isEmpty()) {
                cmb.addItem(null); // Opção vazia
                categorias.forEach(cmb::addItem);
            } else {
                cmb.addItem(new Categoria() {{ setNome("Nenhuma categoria encontrada"); }});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar categorias: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void salvarReceita() {
        String nome = txtNomeReceita.getText().trim();
        String ingredientes = txtIngredientes.getText().trim();
        String preparo = txtModoPreparo.getText().trim();
        Categoria categoria = (Categoria) cmbCategoria.getSelectedItem();
        
        if (nome.isEmpty() || ingredientes.isEmpty() || preparo.isEmpty() || categoria == null) {
            JOptionPane.showMessageDialog(this, "Preencha o Nome, Ingredientes, Modo de Preparo e selecione uma Categoria.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Receita novaReceita = new Receita();
            novaReceita.setNome(nome);
            novaReceita.setIngredientes(ingredientes);
            novaReceita.setModoPreparo(preparo);
            novaReceita.setCategoria(categoria);
            
            new ReceitaDAO().criar(novaReceita);
            
            JOptionPane.showMessageDialog(this, "Receita salva com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar receita: " + ex.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void limparCampos() {
        txtNomeReceita.setText("");
        txtIngredientes.setText("");
        txtModoPreparo.setText("");
        cmbCategoria.setSelectedIndex(0);
    }
}